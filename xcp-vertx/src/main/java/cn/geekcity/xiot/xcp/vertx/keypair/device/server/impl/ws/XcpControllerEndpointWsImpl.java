package cn.geekcity.xiot.xcp.vertx.keypair.device.server.impl.ws;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.vertx.common.ResultHandler;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpControllerEndpoint;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.XcpControllerEndpointHandler;
import io.vertx.core.*;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.http.WebSocketFrame;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.SocketAddress;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * @author ouyang
 */
public class XcpControllerEndpointWsImpl implements XcpControllerEndpoint {

    private static final Logger logger = LoggerFactory.getLogger(XcpControllerEndpointWsImpl.class.getSimpleName());
    private static final int DEFAULT_QUERY_TIMEOUT_MS = 3 * 1000;
    private final Vertx vertx;
    private final ServerWebSocket socket;
    private final String id;
    private final StanzaCodec stanzaCodec;
    private final XcpControllerEndpointHandler handler;
    private final Map<String, Function<IQQuery, Future<IQ>>> queryHandlers = new HashMap<>();
    private final Map<String, ResultHandler> resultHandlers = new HashMap<>();
    private final String stanzaIdBase = UUID.randomUUID().toString();
    private final long stanzaId = 1;

    public XcpControllerEndpointWsImpl(
            Vertx vertx,
            ServerWebSocket socket,
            StanzaCodec stanzaCodec,
            XcpControllerEndpointHandler handler
    ) {
        this.vertx = vertx;
        this.id = socket.textHandlerID();
        this.socket = socket;
        this.socket.endHandler(this::onEnd);
        this.socket.closeHandler(this::onClose);
        this.socket.frameHandler(this::onRecv);
        this.stanzaCodec = stanzaCodec;
        this.handler = handler;
        this.addQueryHandler(Ping.METHOD, this::onPing);

        handler.onActive(this);
    }

    @Override
    public void close() {
        synchronized (this.socket) {
            this.socket.close();
            this.handler.onInactive(this);
        }
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public boolean connected() {
        return (! this.socket.isClosed());
    }

    @Override
    public XcpControllerEndpoint disconnectHandler(Handler<Void> handler) {
        return this;
    }

    @Override
    public XcpControllerEndpoint exceptionHandler(Handler<Throwable> handler) {
        return this;
    }

    @Override
    public XcpControllerEndpoint addQueryHandler(String method, Function<IQQuery, Future<IQ>> handler) {
        logger.info("addQueryHandler: " + method);
        queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpControllerEndpoint send(IQQuery query, Handler<AsyncResult<IQ>> handler) {
        return this.send(query, handler, DEFAULT_QUERY_TIMEOUT_MS);
    }

    @Override
    public XcpControllerEndpoint send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeoutMS) {
        resultHandlers.put(query.id(), new ResultHandler(vertx, logger, query.id(), handler, timeoutMS, resultHandlers::remove));
        this.write(query);
        return this;
    }

    @Override
    public XcpControllerEndpoint send(IQResult result) {
        this.write(result);
        return this;
    }

    @Override
    public XcpControllerEndpoint send(IQError error) {
        this.write(error);
        return this;
    }

    @Override
    public XcpControllerEndpoint send(IQ resultOrError) {
        this.write(resultOrError);
        return this;
    }

    @Override
    public XcpControllerEndpoint send(Message<? extends Notice> message) {
        this.write(message);
        return this;
    }

    @Override
    public SocketAddress localAddress() {
        synchronized (this.socket) {
            return socket.localAddress();
        }
    }

    @Override
    public SocketAddress remoteAddress() {
        synchronized (this.socket) {
            return socket.remoteAddress();
        }
    }

    private void onEnd(Void aVoid) {
        logger.info("onEnd");
    }

    private void onClose(Void aVoid) {
        logger.info("onClose");
        if (handler != null){
            this.handler.onInactive(this);
        }
    }

    private void onRecv(WebSocketFrame frame) {
        try {
            if (frame.isText()) {
                logger.info("recv text frame: " + frame.textData());
                JsonObject o = new JsonObject(frame.textData());
                handleStanza(stanzaCodec.decode(o));
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("recv error: " + e.getMessage());
            if (e instanceof DecodeException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid json: " + e.getMessage()));
            } else if (e instanceof ClassCastException) {
                this.write(new IQError("*", Status.INTERNAL_ERROR, "invalid message: " + e.getMessage()));
            }
        }
    }

    private void handleStanza(Stanza stanza) {
        if (stanza instanceof IQ) {
            IQ iq = (IQ) stanza;

            switch (iq.type()) {
                case QUERY:
                    handleQuery((IQQuery) iq);
                    break;

                case RESULT:
                case ERROR:
                    handleResultOrError(iq);
                    break;

                default:
                    logger.info("invalid message: " + iq.type());
                    break;
            }
        }
    }

    private void handleQuery(IQQuery query) {
        Function<IQQuery, Future<IQ>> handler = queryHandlers.get(query.method());
        if (handler != null) {
            handler.apply(query).onComplete(ar -> {
                if (ar.succeeded()) {
                    this.write(ar.result());
                } else {
                    this.send(query.error(Status.INTERNAL_ERROR, "Query Handler handle error: " + ar.cause().toString()));
                }
            });
        } else {
            logger.info("Query Handler not found: " + query.method());
            this.send(query.error(Status.QUERY_NOT_SUPPORTED, "Query Handler not found"));
        }
    }

    private void handleResultOrError(IQ resultOrError) {
        ResultHandler handler = resultHandlers.remove(resultOrError.id());
        if (handler != null) {
            handler.handle(Future.succeededFuture(resultOrError));
        } else {
            logger.info("Result Handler not found: " + resultOrError.id());
        }
    }

    private Future<IQ> onPing(IQQuery query) {
        Promise<IQ> promise = Promise.promise();

        Ping.Query q = (Ping.Query) query;
        promise.complete(q.result());

        return promise.future();
    }

    private void write(Stanza stanza) {
        JsonObject o = stanzaCodec.encode(stanza);
        String text = o.encode();

        logger.info("send: " + text);

        try {
            this.socket.writeFinalTextFrame(text);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("send failed, exception: " + e);
        }
    }
}