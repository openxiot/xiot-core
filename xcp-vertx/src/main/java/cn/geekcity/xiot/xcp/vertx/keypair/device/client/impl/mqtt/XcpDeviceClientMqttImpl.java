package cn.geekcity.xiot.xcp.vertx.keypair.device.client.impl.mqtt;

import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.vertx.common.ResultHandler;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClient;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClientCipher;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClientVerifier;
import io.netty.handler.codec.mqtt.MqttQoS;
import io.vertx.core.*;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.ClientOptionsBase;
import io.vertx.mqtt.MqttClient;
import io.vertx.mqtt.MqttClientOptions;
import io.vertx.mqtt.messages.MqttConnAckMessage;
import io.vertx.mqtt.messages.MqttPublishMessage;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

/**
 * @author ouyang
 */
public class XcpDeviceClientMqttImpl implements XcpDeviceClient {

    private static final Logger logger = LoggerFactory.getLogger(XcpDeviceClientMqttImpl.class.getSimpleName());
    private static final String DEFAULT_TOPIC = "xcp/device";
    private static final MqttQoS DEFAULT_QOS = MqttQoS.AT_MOST_ONCE;
    private static final int DEFAULT_QUERY_TIMEOUT_MS = 3 * 1000;
    private final Vertx vertx;
    private MqttClientOptions options;
    private MqttClient client;
    private final String did;
    private final String type;
    private XcpDeviceClientCipher cipher;
    private final XcpFrameCodecType frameCodecType;
    private final StanzaCodec stanzaCodec;
    private XcpBinaryCodec frameCodec;
    private Handler<AsyncResult<IQ>> verifiedHandler;
    private Handler<Void> closeHandler;
    private Handler<Throwable> exceptionHandler;
    private final Map<String, Handler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, ResultHandler> resultHandlers = new HashMap<>();
    private final Map<String, Handler<Message<? extends Notice>>> messageHandlers = new HashMap<>();
    private final String id;
    private boolean connected;
    private boolean verified = false;
    private long stanzaId = 1;
    private long timer = 0;

    public XcpDeviceClientMqttImpl(
            String id,
            Vertx vertx,
            MqttClientOptions options,
            String productId,
            String serialNumber,
            String type,
            XcpDeviceClientCipher cipher,
            XcpFrameCodecType frameCodecType
    ) {
        this.id = id;
        this.vertx = vertx;

        if (options != null) {
            this.options = options;
            this.client = MqttClient.create(vertx, options);
        }

        this.did = serialNumber + "@" + productId;
        this.type = type;
        this.cipher = cipher;
        this.frameCodecType = frameCodecType;
        this.stanzaCodec = StanzaCodec.getInstance();
    }

    @Override
    public XcpDeviceClient options(ClientOptionsBase options) {
        if (connected) {
            throw new IllegalStateException("client is started!");
        }

        if (!(options instanceof MqttClientOptions)) {
            throw new IllegalStateException("options should be instance of MqttClientOptions but " + options.getClass().getSimpleName());
        }

        this.options = (MqttClientOptions) options;
        this.client = MqttClient.create(vertx, this.options);
        return this;
    }

    @Override
    public XcpDeviceClient cipher(XcpDeviceClientCipher cipher) {
        if (connected) {
            throw new IllegalStateException("client is started!");
        }

        this.cipher = cipher;
        return this;
    }

    @Override
    public XcpDeviceClient connect(String host, int port, Handler<AsyncResult<IQ>> verifiedHandler) {
        doConnect(host, port,  verifiedHandler);
        return this;
    }

    @Override
    public XcpDeviceClient disconnect() {
        this.client.disconnect();
        this.connected = false;
        this.verified = false;

        stopPingTimer();
        return this;
    }

    @Override
    public XcpDeviceClient disconnect(Handler<AsyncResult<Void>> disconnectHandler) {
        this.send(new Byebye.Query(this.nextStanzaId()), ar -> {
            this.client.disconnect(x -> {
                if (disconnectHandler != null) {
                    disconnectHandler.handle(Future.succeededFuture());
                }
            });
            this.connected = false;
            this.verified = false;
        });

        return this;
    }

    @Override
    public XcpDeviceClient closeHandler(Handler<Void> closeHandler) {
        this.closeHandler = closeHandler;
        return this;
    }

    @Override
    public XcpDeviceClient exceptionHandler(Handler<Throwable> handler) {
        exceptionHandler = handler;
        return this;
    }

    @Override
    public XcpDeviceClient addQueryHandler(String method, Handler<IQQuery> handler) {
        logger.info("addQueryHandler: " + method);
        queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpDeviceClient addMessageHandler(String topic, Handler<Message<? extends Notice>> handler) {
        logger.info("addMessageHandler: " + topic);
        messageHandlers.put(topic, handler);
        return this;
    }

    @Override
    public XcpDeviceClient send(IQQuery query, Handler<AsyncResult<IQ>> handler) {
        return this.send(query, handler, DEFAULT_QUERY_TIMEOUT_MS);
    }

    @Override
    public XcpDeviceClient send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeoutMS) {
        resultHandlers.put(query.id(), new ResultHandler(vertx, logger, query.id(), handler, timeoutMS, resultHandlers::remove));
        this.write(query);
        return this;
    }

    @Override
    public Future<IQ> send(IQQuery query) {
        Promise<IQ> promise = Promise.promise();
        this.send(query, promise);
        return promise.future();
    }

    @Override
    public XcpDeviceClient send(IQResult result) {
        this.write(result);
        return this;
    }

    @Override
    public XcpDeviceClient send(IQError error) {
        this.write(error);
        return this;
    }

    @Override
    public XcpDeviceClient send(Message<? extends Notice> message) {
        this.write(message);
        return this;
    }

    @Override
    public String nextStanzaId() {
        return id + "#" + stanzaId++;
    }

    @Override
    public String did() {
        return did;
    }

    @Override
    public String type() {
        return type;
    }

    @Override
    public boolean connected() {
        return connected;
    }

    @Override
    public void frameCodec(XcpBinaryCodec codec) {
        this.frameCodec = codec;
    }

    private void doConnect(String host, int port, Handler<AsyncResult<IQ>> verifiedHandler) {
        this.verifiedHandler = verifiedHandler;
        this.client.connect(port, host, this::onConnect);
    }

    private void onConnect(AsyncResult<MqttConnAckMessage> ar) {
        if (ar.succeeded()) {
            logger.info("connAckMessage received !");
            this.client.publishHandler(this::onPublish);
            this.client.closeHandler(this::onClose);
            this.client.pingResponseHandler(this::onPing);
            this.connected = true;
            startVerify("1.0");
        } else {
            this.verifiedHandler.handle(Future.failedFuture(ar.cause()));
        }
    }

    private void startPingTimer() {
        if (verified) {
            stopPingTimer();

            int timeout = options.getIdleTimeout() * 1000 / 3 - 1;
            if (timeout < 3) {
                timeout = 3;
            }

            this.timer = vertx.setTimer(timeout, id -> this.client.ping());
        }
    }

    private void stopPingTimer() {
        vertx.cancelTimer(this.timer);
    }

    private void onPing(Void v) {
        logger.info("onPing [" + this.did() + "]");
    }

    private void startVerify(String version) {
        XcpDeviceClientVerifier verifier = XcpDeviceClientVerifier.create(logger, this, version, cipher, frameCodecType);
        verifier.start()
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        logger.info("startVerify succeeded, frameCodec: " + ar.result().getFrameCodecType().toString());
                        verified = true;
                        verifiedHandler.handle(Future.succeededFuture());
                    } else {
                        Throwable t = ar.cause();
                        if (t != null) {
                            if (t instanceof IotError) {
                                IotError e = (IotError) t;
                                logger.info("startVerify failed, status: " + e.status() + ", description: " + e.description());
                            } else {
                                logger.info("startVerify failed: " + ar.cause().getMessage());
                            }
                        }

                        verified = false;
                        verifiedHandler.handle(Future.failedFuture(t));
                        this.disconnect();
                    }
                });
    }

    private void onEnd(Void aVoid) {
        logger.info("onEnd");
    }

    private void onClose(Void aVoid) {
        logger.info("onClose");

        synchronized (this) {
            if (this.closeHandler != null) {
                this.closeHandler.handle(null);
            }

            this.connected = false;
            this.frameCodec = null;
        }
    }

    private void onPublish(MqttPublishMessage message) {
        try {
            logger.info("recv message [" + message.qosLevel() + "] " + message.payload().toString(Charset.defaultCharset()));
            JsonObject o = new JsonObject(message.payload().toString(Charset.defaultCharset()));
            handleStanza(stanzaCodec.decode(o));

//            if (message.qosLevel() == MqttQoS.AT_LEAST_ONCE) {
//                mqttClient.publishAcknowledge(message.messageId());
//            } else if (message.qosLevel() == MqttQoS.EXACTLY_ONCE) {
//                mqttClient.publishReceived(message.messageId());
//            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("onRecv error: " + e);

            if (e instanceof DecodeException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid json: " + e.getMessage()));
            } else if (e instanceof ClassCastException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid message: " + e.getMessage()));
            }
        }

        startPingTimer();
    }

    private void handleStanza(Stanza stanza) {
        switch (stanza.stanzaType()) {
            case IQ:
                handleIQ(stanza);
                break;

            case MESSAGE:
                handleMessage(stanza);
                break;

            default:
                break;
        }
    }

    private void handleIQ(Stanza stanza) {
        if (stanza instanceof IQ) {
            IQ iq = (IQ) stanza;

            switch (iq.type()) {
                case ERROR:
                case RESULT:
                    handleResultOrError(iq);
                    break;

                case QUERY:
                    handleQuery((IQQuery) iq);
                    break;

                default:
                    logger.info("invalid iq: " + iq.type());
                    break;
            }
        }
    }

    private void handleMessage(Stanza stanza) {
        if (stanza instanceof Message) {
            Message<? extends Notice> message = (Message<? extends Notice>) stanza;
            Handler<Message<? extends Notice>> handler = messageHandlers.get(message.topic());
            if (handler != null) {
                handler.handle(message);
            } else {
                logger.info("message handler not found: " + message.topic());
            }
        }
    }

    private void handleResultOrError(IQ resultOrError) {
        ResultHandler handler = resultHandlers.remove(resultOrError.id());
        if (handler != null) {
            handler.handle(Future.succeededFuture(resultOrError));
        }
    }

    private void handleQuery(IQQuery query) {
        Handler<IQQuery> handler = queryHandlers.get(query.method());
        if (handler != null) {
            handler.handle(query);
        } else {
            this.send(query.error(Status.QUERY_NOT_SUPPORTED, "Query Handler not found"));
        }
    }

    private void write(Stanza stanza) {
        JsonObject o = stanzaCodec.encode(stanza);
        String text = o.encode();

        try {
            logger.info("send [" + DEFAULT_QOS + "] " + text);
            this.client.publish(DEFAULT_TOPIC, Buffer.buffer(text), DEFAULT_QOS, false, false);
        } catch (Exception e) {
            logger.error("send error: ", e);
        }
    }
}