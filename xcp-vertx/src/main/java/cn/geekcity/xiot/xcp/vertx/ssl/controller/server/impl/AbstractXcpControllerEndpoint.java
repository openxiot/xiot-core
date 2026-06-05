package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerEndpoint;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.json.JsonObject;

import java.util.function.BiFunction;

/**
 * @author malongbo
 */
public abstract class AbstractXcpControllerEndpoint implements XcpControllerEndpoint {

    protected final Logger logger;
    protected final Vertx vertx;
    protected final String userId;
    protected String homeId;

    protected final String id;
    protected boolean connected = false;
    protected final StanzaCodec stanzaCodec;

    protected final Object connectLocker = new Object();
    protected final Object writeLocker = new Object();

    protected Handler<Void> closeHandler;
    protected Handler<Throwable> exceptionHandler;
    protected Handler<XcpControllerEndpoint> inactiveHandler;
    protected BiFunction<XcpControllerEndpoint, IQQuery, Future<IQ>> queryHandler;


    public AbstractXcpControllerEndpoint(Logger logger, Vertx vertx, String id, StanzaCodec stanzaCodec, String userId) {
        this.logger = logger;
        this.vertx = vertx;
        this.id = id;
        this.stanzaCodec = stanzaCodec;
        this.userId = userId;
    }

    @Override
    public String userId() {
        return userId;
    }

    @Override
    public void homeId(String homeId) {
        this.homeId = homeId;
    }

    @Override
    public String homeId() {
        return homeId;
    }

    @Override
    public XcpControllerEndpoint closeHandler(Handler<Void> handler) {
        this.closeHandler = handler;
        return this;
    }

    @Override
    public XcpControllerEndpoint exceptionHandler(Handler<Throwable> handler) {
        this.exceptionHandler = handler;
        return this;
    }

    @Override
    public XcpControllerEndpoint inactiveHandler(Handler<XcpControllerEndpoint> handler) {
        this.inactiveHandler = handler;
        return this;
    }

    @Override
    public XcpControllerEndpoint queryHandler(BiFunction<XcpControllerEndpoint, IQQuery, Future<IQ>> handler) {
        this.queryHandler = handler;
        return this;
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public boolean connected() {
        return this.connected;
    }

    protected void onException(Throwable cause) {
        logger.info(String.format("onException, remote address: %s, cause: %s", this.remoteAddress().toString(), cause.getMessage()));

        if (this.exceptionHandler != null) {
            this.exceptionHandler.handle(cause);
        }
    }

    protected void onClose(Void event) {
        logger.info(String.format("onClose, remote address: " + this.remoteAddress().toString()));

        synchronized (connectLocker) {
            this.connected = false;
        }

        if (this.inactiveHandler != null) {
            this.inactiveHandler.handle(this);
        }

        if (this.closeHandler != null) {
            this.closeHandler.handle(event);
        }
    }

    protected void onEnd(Void event) {
        logger.info("onEnd, remote address: " + this.remoteAddress().toString());

        synchronized (connectLocker) {
            this.connected = false;
        }

        if (this.inactiveHandler != null) {
            this.inactiveHandler.handle(this);
        }
    }

    protected void onReceive(JsonObject o) {
        handleStanza(stanzaCodec.decode(o));
    }

    protected void handleStanza(Stanza stanza) {
        switch (stanza.stanzaType()) {
            case IQ:
                handleIQ((IQ) stanza);
                break;

            case MESSAGE:
            default:
                logger.info("handleStanza: stanza not supported: " + stanza.stanzaType());
                break;
        }
    }

    private void handleIQ(IQ iq) {
        switch (iq.type()) {
            case QUERY:
                handleIQQuery((IQQuery) iq);
                break;

            case RESULT:
            case ERROR:
            default:
                logger.info("handleIQ: stanza not supported: " + iq.type());
                break;
        }
    }

    private void handleIQQuery(IQQuery query) {
        if (this.queryHandler == null) {
            this.send(query.error(Status.INTERNAL_ERROR, "queryHandler is null!"));
        } else {
            queryHandler.apply(this, query).onComplete(ar -> {
                if (ar.succeeded()) {
                    this.write(ar.result());
                } else {
                    this.send(query.error(Status.INTERNAL_ERROR, ar.cause().getMessage()));
                }
            });
        }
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
    public XcpControllerEndpoint send(Message<? extends Notice> message) {
        this.write(message);
        return this;
    }

    abstract protected void write(Stanza stanza);
}
