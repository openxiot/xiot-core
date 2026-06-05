package cn.geekcity.xiot.xcp.vertx.ssl.device.client.impl.mqtt.paho;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.common.ResultHandler;
import cn.geekcity.xiot.xcp.vertx.ssl.device.client.XcpsDeviceClient;
import io.vertx.core.*;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;
import org.eclipse.paho.client.mqttv3.*;

import javax.net.ssl.SSLSocketFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author ouyang
 */
public class XcpsDeviceClientPahoImpl implements XcpsDeviceClient, MqttCallback {

    private static final Logger logger = LoggerFactory.getLogger(XcpsDeviceClientPahoImpl.class.getSimpleName());
    private static final String MQTT_TOPIC_STANZA = "stanza";

    private static final int DEFAULT_QUERY_TIMEOUT_MS = 3 * 1000;
    private final Vertx vertx;
    private IMqttClient client;
    private final MqttConnectOptions options;
    private final String did;
    private final String type;
    private final StanzaCodec stanzaCodec;
    private Handler<AsyncResult<Void>> connectHandler;
    private Handler<Void> closeHandler;
    private Handler<Throwable> exceptionHandler;
    private final Map<String, Handler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, ResultHandler> resultHandlers = new HashMap<>();
    private final Map<String, Handler<Message<? extends Notice>>> messageHandlers = new HashMap<>();
    private final String id;
    private boolean connected;
    private long stanzaId = 1;

    public XcpsDeviceClientPahoImpl(
            Vertx vertx,
            SSLSocketFactory factory,
            String did,
            String type
    ) {
        if (vertx == null) {
            throw new IllegalArgumentException("vertx is null");
        }

        if (factory == null) {
            throw new IllegalArgumentException("factory is null");
        }

        logger.info("option.ssl = " + true);

        this.id = generateId();
        this.vertx = vertx;
        this.options = MqttConnectOptionsFactory.create(factory);
        this.did = did;
        this.type = type;
        this.stanzaCodec = StanzaCodec.getInstance();
    }

    private String generateId() {
        String[] fields = UUID.randomUUID().toString().split("-");
        return fields[fields.length - 1];
    }

    @Override
    public XcpsDeviceClient connect(String host, int port, Handler<AsyncResult<Void>> connectHandler) {
        doConnect(host, port, connectHandler);
        return this;
    }

    @Override
    public XcpsDeviceClient disconnect() {
        if (client != null) {
            _disconnect()
                    .onSuccess(x -> {
                        logger.info("disconnect ok!");
                    })
                    .onFailure(e -> {
                        logger.info("disconnect failed: " + e.getMessage());
                    });
        }

        connected = false;
        return this;
    }

    @Override
    public XcpsDeviceClient disconnect(Handler<AsyncResult<Void>> disconnectHandler) {
        this.send(new Byebye.Query(this.nextStanzaId()), ar -> {
            if (disconnectHandler != null) {
                disconnectHandler.handle(Future.succeededFuture());
            }

            if (client != null) {
                _disconnect()
                        .onSuccess(x -> {
                            logger.info("disconnect ok!");
                        })
                        .onFailure(e -> {
                            logger.info("disconnect failed: " + e.getMessage());
                        });
            }

            this.connected = false;

//            stopPingTimer();
        });

        return this;
    }

    @Override
    public XcpsDeviceClient closeHandler(Handler<Void> closeHandler) {
        this.closeHandler = closeHandler;
        return this;
    }

    @Override
    public XcpsDeviceClient exceptionHandler(Handler<Throwable> handler) {
        exceptionHandler = handler;
        return this;
    }

    @Override
    public XcpsDeviceClient addQueryHandler(String method, Handler<IQQuery> handler) {
        logger.info("addQueryHandler: " + method);
        queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpsDeviceClient addMessageHandler(String topic, Handler<Message<? extends Notice>> handler) {
        logger.info("addMessageHandler: " + topic);
        messageHandlers.put(topic, handler);
        return this;
    }

    @Override
    public XcpsDeviceClient send(IQQuery query, Handler<AsyncResult<IQ>> handler) {
        return this.send(query, handler, DEFAULT_QUERY_TIMEOUT_MS);
    }

    @Override
    public XcpsDeviceClient send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeoutMS) {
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
    public XcpsDeviceClient send(IQResult result) {
        this.write(result);
        return this;
    }

    @Override
    public XcpsDeviceClient send(IQError error) {
        this.write(error);
        return this;
    }

    @Override
    public XcpsDeviceClient send(Message<? extends Notice> message) {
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

    private void doConnect(String host, int port, Handler<AsyncResult<Void>> connectHandler) {
        try {
            this.connectHandler = connectHandler;
            this.client = new MqttClient(String.format("wss://%s:%d/%s/%s", host, port, did, type), id);
            this.client.setCallback(this);
            this._connect()
                    .compose(x -> this._subscribe(MQTT_TOPIC_STANZA))
                    .onSuccess(x -> {
                        connectHandler.handle(Future.succeededFuture(null));
                    })
                    .onFailure(e -> {
                        connectHandler.handle(Future.failedFuture(e));
                    });
        } catch (MqttException e) {
            connectHandler.handle(Future.failedFuture(e));
        }
    }

    private Future<Void> _connect() {
        Promise<Void> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        client.connect(options);
                        p.complete();
                    } catch (MqttException e) {
                        p.fail(e);
                    }
                },
                promise
        );

        return promise.future();
    }

    private Future<Void> _disconnect() {
        Promise<Void> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        client.disconnect();
                        p.complete();
                    } catch (MqttException e) {
                        p.fail(e);
                    }
                },
                promise
        );

        return promise.future();
    }

    private Future<Void> _subscribe(String topic) {
        Promise<Void> promise = Promise.promise();

        vertx.executeBlocking(
                p -> {
                    try {
                        client.subscribe(topic);
                        p.complete();
                    } catch (MqttException e) {
                        p.fail(e);
                    }
                },
                promise
        );

        return promise.future();
    }

    private void handleStanza(String string) {
        try {
            JsonObject o = new JsonObject(string);
            handleStanza(stanzaCodec.decode(o));
        } catch (Exception e) {
            if (e instanceof DecodeException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid json: " + e.getMessage()));
            } else {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid message: " + e.getMessage()));
            }
        }

//        startPingTimer();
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
            logger.info("send: " + text);
            MqttMessage message = new MqttMessage();
            message.setPayload(text.getBytes());
            message.setQos(2);
            client.publish(MQTT_TOPIC_STANZA, message);
        } catch (Exception e) {
            logger.error("send error: " + e);
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        connected = false;
        closeHandler.handle(null);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        String payload = new String(message.getPayload());
        logger.info("onPublish: " + topic + " -> " + payload);

        switch (topic) {
            case MQTT_TOPIC_STANZA:
                handleStanza(payload);
                break;

            default:
                break;
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
    }
}