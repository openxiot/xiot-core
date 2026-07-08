package cn.geekcity.xiot.xcp.vertx.ssl.device.client.impl.ws;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.common.ResultHandler;
import cn.geekcity.xiot.xcp.vertx.ssl.device.client.XcpsDeviceClient;
import io.vertx.core.*;
import io.vertx.core.http.*;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author ouyang
 */
public class XcpsDeviceClientWsImpl implements XcpsDeviceClient {

    private static final Logger logger = LoggerFactory.getLogger(XcpsDeviceClientWsImpl.class.getSimpleName());
    private static final int DEFAULT_QUERY_TIMEOUT_MS = 3 * 1000;
    private static final int DEFAULT_MIN_HEARTBEAT_MS = 30 * 1000;
    private final Vertx vertx;
    private final HttpClientOptions options;
    private final HttpClient client;
    private final String did;
    private final String type;
    private final StanzaCodec stanzaCodec;
    private WebSocket socket;
    private Handler<AsyncResult<Void>> connectHandler;
    private Handler<Void> closeHandler;
    private Handler<Throwable> exceptionHandler;
    private final Map<String, Handler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, ResultHandler> resultHandlers = new HashMap<>();
    private final Map<String, Handler<Message<? extends Notice>>> messageHandlers = new HashMap<>();
    private final String id;
    private boolean connected;
    private long stanzaId = 1;
    private long timer = -1;
    private final int timeout;
    private long lastSentTime = 0;

    public XcpsDeviceClientWsImpl(
            Vertx vertx,
            HttpClientOptions options,
            String did,
            String type
    ) {
        if (vertx == null) {
            throw new IllegalArgumentException("vertx is null");
        }

        if (options == null) {
            throw new IllegalArgumentException("options is null");
        }

        logger.info("option.ssl = " + options.isSsl());

        this.id = generateId();
        this.vertx = vertx;
        this.options = options;
        this.client = vertx.createHttpClient(options);
        this.did = did;
        this.type = type;
        this.stanzaCodec = StanzaCodec.getInstance();
        this.timeout = Math.max(options.getIdleTimeout() * 1000 / 2, DEFAULT_MIN_HEARTBEAT_MS);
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
        if (socket != null) {
            this.socket.close();
        }

        this.connected = false;

        stopPingTimer();
        return this;
    }

    @Override
    public XcpsDeviceClient disconnect(Handler<AsyncResult<Void>> disconnectHandler) {
        this.send(new Byebye.Query(this.nextStanzaId()), ar -> {
            if (disconnectHandler != null) {
                disconnectHandler.handle(ar.succeeded() ? Future.succeededFuture() : Future.failedFuture(ar.cause()));
            }

            if (socket != null) {
                this.socket.close();
            }

            this.connected = false;

            stopPingTimer();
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
        String uri = "/v1/" + did + "/" + type;

        logger.info(String.format("doConnect: %s://%s:%d%s", options.isSsl() ? "wss" : "ws", host, port, uri));

        WebSocketConnectOptions options = new WebSocketConnectOptions()
                .setHost(host)
                .setPort(port)
                .setURI(uri);

        this.connectHandler = connectHandler;
        this.client.webSocket(options, this::onHandshake);
    }

    private void onHandshake(AsyncResult<WebSocket> ar) {
        if (ar.succeeded()) {
            this.socket = ar.result();
            this.socket.frameHandler(this::onRecv);
            this.socket.endHandler(this::onEnd);
            this.socket.closeHandler(this::onClose);
            this.socket.exceptionHandler(this::onException);
            this.connected = true;
            this.connectHandler.handle(Future.succeededFuture());
            startPingTimer();
        } else {
            logger.error("handshake failed: " + ar.cause().getMessage());

            if (socket != null) {
                this.socket.close();
            }

            this.connectHandler.handle(Future.failedFuture(ar.cause()));
        }
    }

    private void startPingTimer() {
        if (connected) {
            stopPingTimer();
            this.timer = vertx.setPeriodic(timeout, this::sendHeartbeatIfNecessary);
        }
    }

    private void stopPingTimer() {
        if (this.timer >= 0) {
            vertx.cancelTimer(this.timer);
            this.timer = -1;
        }
    }

    private void sendHeartbeatIfNecessary(long id) {
        if (System.currentTimeMillis() - lastSentTime < timeout) {
            return;
        }
        send(new Ping.Query(nextStanzaId())).onComplete(x -> {});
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

            stopPingTimer();
        }
    }

    private void onException(Throwable throwable) {
        logger.info("onException: " + throwable);
        if (exceptionHandler != null) {
            exceptionHandler.handle(throwable);
        }
    }

    private void onRecv(WebSocketFrame frame) {
        try {
            if (frame.isText()) {
                logger.info("recv: " + frame.textData());
                JsonObject o = new JsonObject(frame.textData());
                handleStanza(stanzaCodec.decode(o));
            } else {
                logger.info("onRecv: " + frame.type());
            }
        } catch (Exception e) {
            logger.error("onRecv error: " + e.getMessage());
        }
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
            this.socket.writeFinalTextFrame(text);
            this.lastSentTime = System.currentTimeMillis();
        } catch (Exception e) {
            logger.error("send error: " + e);
        }
    }
}