package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Hello;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.stanza.iq.user.SetUserEventFilter;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerEndpoint;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerServer;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * xcp controller server 的一些通用实现.
 *
 * @author malongbo
 */
public abstract class AbstractXcpControllerServer implements XcpControllerServer {

    protected final Logger logger;
    protected final Vertx vertx;
    protected final StanzaCodec stanzaCodec;
    protected Handler<Void> closeHandler;
    protected Handler<Throwable> exceptionHandler;
    protected final Map<String, BiFunction<XcpControllerEndpoint, IQQuery, Future<IQ>>> queryHandlers = new HashMap<>();

    // userId: (id: endpoint)
    protected final Map<String, Map<String, XcpControllerEndpoint>> users = new HashMap<>();

    public AbstractXcpControllerServer(Logger logger, Vertx vertx, StanzaCodec codec) {
        this.logger = logger;
        this.vertx = vertx;
        this.stanzaCodec = codec;
        this.addQueryHandler(SetUserEventFilter.METHOD, this::onSetUserEventFilter);
    }

    /**
     * add keepalive pipeline handler.
     *
     * @param pipeline channel pipeline
     * @param keepAliveTimeout timeout in seconds
     */
    protected void initKeepAlive(ChannelPipeline pipeline, int keepAliveTimeout) {
        pipeline.addBefore("handler", "keepAlive", new IdleStateHandler(keepAliveTimeout, 0, 0));
        pipeline.addBefore("handler", "keepAliveTimeout", new ChannelDuplexHandler() {

            @Override
            public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
                if (evt instanceof IdleStateEvent) {
                    IdleStateEvent e = (IdleStateEvent) evt;
                    if (e.state() == IdleState.READER_IDLE) {
                        ctx.channel().close();
                    }
                }
                super.userEventTriggered(ctx, evt);
            }
        });
    }

    @Override
    public XcpControllerServer addQueryHandler(String method, BiFunction<XcpControllerEndpoint, IQQuery, Future<IQ>> handler) {
        this.queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpControllerServer closeHandler(Handler<Void> closeHandler) {
        this.closeHandler = closeHandler;
        return this;
    }

    @Override
    public XcpControllerServer exceptionHandler(Handler<Throwable> handler) {
        exceptionHandler = handler;
        return this;
    }

    @Override
    public Future<XcpControllerServer> listen() {
        Promise<XcpControllerServer> promise = Promise.promise();
        listen(promise);
        return promise.future();
    }


    @Override
    public Future<XcpControllerServer> listen(int port) {
        Promise<XcpControllerServer> promise = Promise.promise();
        listen(port, promise);
        return promise.future();
    }
    @Override
    public Future<XcpControllerServer> listen(String host, int port) {
        Promise<XcpControllerServer> promise = Promise.promise();
        listen(host, port, promise);
        return promise.future();
    }

    protected void onException(Throwable event) {
        if (this.exceptionHandler != null) {
            this.exceptionHandler.handle(event);
        }
    }

    protected void onClose(Void event) {
        if (this.closeHandler != null) {
            this.closeHandler.handle(event);
        }
    }

    protected void onInactive(XcpControllerEndpoint endpoint) {
        logger.info(String.format("endpoint inactive, id: %s, remote address: %s", endpoint.id(), endpoint.remoteAddress().toString()));

        Map<String, XcpControllerEndpoint> endpoints = this.users.get(endpoint.userId());
        if (endpoints != null) {
            endpoints.remove(endpoint.id());
            logger.info("endpoints: " + endpoints.size() + " for user: " + endpoint.userId());
        }
    }

    protected void onActive(XcpControllerEndpoint endpoint) {
        logger.info(String.format("endpoint active, id: %s, remote address: %s", endpoint.id(), endpoint.remoteAddress().toString()));

        Map<String, XcpControllerEndpoint> endpoints = users.computeIfAbsent(endpoint.userId(), k -> new HashMap<>());
        endpoints.put(endpoint.id(), endpoint);

        logger.info("endpoints: " + endpoints.size() + " for user: " + endpoint.userId());
    }

    @Override
    public XcpControllerServer send(Message<? extends Notice> message) {
        return this.send(null, null, message);
    }

    @Override
    public XcpControllerServer send(String userId, String homeId, Message<? extends Notice> message) {
        logger.info(String.format("send, id: %s, userId: %s, homeId: %s, users.size = %d, message.type: %s",
                message.id(), userId, homeId, users.size(), message.type()));

        if (userId == null) {
            userId = "null";
        }

        Map<String, XcpControllerEndpoint> endpoints = users.get(userId);
        if (endpoints != null) {
            logger.info("found endpoints.size: " + endpoints.size() + " for userId: " + userId);

            for (XcpControllerEndpoint endpoint : endpoints.values()) {
                logger.info("found a endpoint [" + endpoint.id() + "] for userId: " + userId);

                if (homeId == null) {
                    endpoint.send(message);
                } else {
                    if (homeId.equals(endpoint.homeId())) {
                        endpoint.send(message);
                    }
                }
            }
        } else {
            logger.info("endpoints not found for userId: " + userId);
        }

        return this;
    }

    protected Future<IQ> onHello(XcpControllerEndpoint endpoint, IQQuery query) {
        Hello.Query q = (Hello.Query) query;
        return Future.succeededFuture(q.result());
    }

    protected Future<IQ> onPing(XcpControllerEndpoint endpoint, IQQuery query) {
        Ping.Query q = (Ping.Query) query;
        return Future.succeededFuture(q.result());
    }

    protected Future<IQ> onByebye(XcpControllerEndpoint endpoint, IQQuery query) {
        Byebye.Query q = (Byebye.Query) query;
        return Future.succeededFuture(q.result());
    }

    private Future<IQ> onSetUserEventFilter(XcpControllerEndpoint endpoint, IQQuery query) {
        SetUserEventFilter.Query q = (SetUserEventFilter.Query) query;
        endpoint.homeId(q.spaceId());
        return Future.succeededFuture(q.result());
    }

    protected Future<IQ> handleQuery(XcpControllerEndpoint endpoint, IQQuery query) {
        BiFunction<XcpControllerEndpoint, IQQuery, Future<IQ>> handler = queryHandlers.get(query.method());
        if (handler != null) {
            return handler.apply(endpoint, query);
        } else {
            String msg = String.format("query handler for %s is not found", query.method());
            logger.warn(msg);
            return Future.succeededFuture(query.error(Status.QUERY_NOT_SUPPORTED, msg));
        }
    }
}
