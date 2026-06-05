package cn.geekcity.xiot.xcp.vertx.keypair.device.client.impl.ws;

import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.vertx.common.ResultHandler;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.constant.Constant;
import cn.geekcity.xiot.xcp.common.authentication.XcpFrameCodecType;
import cn.geekcity.xiot.xcp.common.authentication.codec.XcpBinaryCodec;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClient;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClientCipher;
import cn.geekcity.xiot.xcp.vertx.keypair.device.client.XcpDeviceClientVerifier;
import io.vertx.core.*;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.buffer.impl.BufferImpl;
import io.vertx.core.http.*;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.ClientOptionsBase;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ouyang
 */
public class XcpDeviceClientWsImpl implements XcpDeviceClient {

    private static final Logger logger = LoggerFactory.getLogger(XcpDeviceClientWsImpl.class);
    private static final int DEFAULT_QUERY_TIMEOUT_MS = 3 * 1000;
    private final Vertx vertx;
    private HttpClientOptions options;
    private HttpClient client;
    private final String did;
    private final String type;
    private XcpDeviceClientCipher cipher;
    private final XcpFrameCodecType frameCodecType;
    private final StanzaCodec stanzaCodec;
    private XcpBinaryCodec frameCodec;
    private WebSocket socket;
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

    public XcpDeviceClientWsImpl(
            String id,
            Vertx vertx,
            HttpClientOptions options,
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
            this.client = vertx.createHttpClient(options);
        }

        this.did = serialNumber + "@" + productId;
        this.type = type;
        this.cipher = cipher;
        this.frameCodecType = frameCodecType;
        this.stanzaCodec = StanzaCodec.getInstance();

        logger.info("XcpDeviceClientWsImpl");
    }

    @Override
    public XcpDeviceClient options(ClientOptionsBase options) {
        if (connected) {
            throw new IllegalStateException("client is started!");
        }

        if (!(options instanceof HttpClientOptions)) {
            throw new IllegalStateException("options should be instance of HttpClientOptions but " + options.getClass().getSimpleName());
        }

        this.options = (HttpClientOptions) options;
        this.client = vertx.createHttpClient(this.options);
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
        this.socket.close();
        this.connected = false;
        this.verified = false;

        stopPingTimer();
        return this;
    }

    @Override
    public XcpDeviceClient disconnect(Handler<AsyncResult<Void>> disconnectHandler) {
        this.send(new Byebye.Query(this.nextStanzaId()), ar -> {
            if (disconnectHandler != null) {
                disconnectHandler.handle(Future.succeededFuture());
            }

            this.socket.close();
            this.connected = false;
            this.verified = false;

            stopPingTimer();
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
        WebSocketConnectOptions options = new WebSocketConnectOptions()
                .setHost(host)
                .setPort(port)
                .setURI(Constant.ENDPOINT_URI);
        this.client.webSocket(options, this::onHandshake);
    }

    private void onHandshake(AsyncResult<WebSocket> ar) {
        if (ar.succeeded()) {
            this.socket = ar.result();
            this.socket.frameHandler(this::onRecv);
            this.socket.endHandler(this::onEnd);
            this.socket.closeHandler(this::onClose);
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

            this.timer = vertx.setTimer(timeout, id -> send(new Ping.Query(nextStanzaId())).onComplete(x -> {}));
        }
    }

    private void stopPingTimer() {
        vertx.cancelTimer(this.timer);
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
            this.stopPingTimer();
        }
    }

    private void onRecv(WebSocketFrame frame) {
        try {
            if (frame.isBinary()) {
                if (frameCodec == null) {
                    logger.error("frameCodec is null, but frame is binary");
                } else {
                    byte[] out = frameCodec.decrypt(frame.binaryData().getBytes());
                    Buffer buffer = BufferImpl.buffer(out);
                    logger.info("recv binary frame: " + buffer);
                    JsonObject o = new JsonObject(buffer.toString().trim());
                    handleStanza(stanzaCodec.decode(o));
                }
            } else if (frame.isText()) {
                logger.info("recv text frame: " + frame.textData());
                JsonObject o = new JsonObject(frame.textData());
                handleStanza(stanzaCodec.decode(o));
            }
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
            if (frameCodec == null) {
                logger.info("send text frame: " + text);
                this.socket.writeFinalTextFrame(text);
            } else {
                logger.info("send binary frame: " + text);
                byte[] out = frameCodec.encrypt(text.getBytes());
                Buffer buffer = Buffer.buffer(out);
                this.socket.writeFinalBinaryFrame(buffer);
            }
        } catch (Exception e) {
            logger.error("send error: " + e);
        }
    }
}