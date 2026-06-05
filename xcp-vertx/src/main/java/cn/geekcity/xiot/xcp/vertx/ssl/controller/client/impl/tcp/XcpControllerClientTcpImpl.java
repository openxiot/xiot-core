package cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.tcp;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.vertx.common.ResultHandler;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.XcpControllerClient;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.AbstractXcpControllerClient;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.net.NetSocket;
import io.vertx.core.net.impl.NetSocketImpl;

/**
 * Tcp 版 Controller Client 实现.
 *
 * @author malongbo
 */
public class XcpControllerClientTcpImpl extends AbstractXcpControllerClient {

    private static final Logger logger = LoggerFactory.getLogger(XcpControllerClientTcpImpl.class.getSimpleName());

    /**
     * 默认的发送 iq query 消息后接收 result 的超时时间. 单位毫秒
     */
    private static final int DEFAULT_QUERY_TIMEOUT = 3 * 1000;

    private NetSocketImpl socket;
    private final XcpControllerClientTcpOptions options;

    private final Object connectLocker = new Object();
    private final Object writeLocker = new Object();

    public XcpControllerClientTcpImpl(Vertx vertx, XcpControllerClientTcpOptions options, StanzaCodec codec) {
        super(logger, vertx, codec);
        this.options = (options == null) ? new XcpControllerClientTcpOptions() : options;
    }

    @Override
    public XcpControllerClient connect(String token, Handler<AsyncResult<IQ>> verifiedHandler) {
        logger.info(String.format("start connect to server %s:%d", options.getDefaultHost(), options.getDefaultPort()));

        this.verifiedHandler = verifiedHandler;

        if (this.connectedToServer) {
            logger.warn("already connected to server, you do not need to connect again!");
            return this;
        }

        vertx.createNetClient(options).connect(options.getDefaultPort(), options.getDefaultHost(), this::onHandshake);

        return this;
    }

    private void onHandshake(AsyncResult<NetSocket> ar) {
        if (ar.succeeded()) {
            logger.info(String.format("connected to %s:%d, and keepalive interval is: %d seconds",
                    options.getDefaultHost(), options.getDefaultPort(), options.getKeepAliveInterval()));

            synchronized (connectLocker) {
                this.connectedToServer = true;
            }

            this.socket = (NetSocketImpl) ar.result();
            this.initChannel(this.socket.channelHandlerContext().pipeline());
            this.socket.closeHandler(this::onClosed);
            this.socket.exceptionHandler(this::onException);
            this.socket.handler(this::onReceived);
            this.socket.endHandler(this::onEnd);

            if (this.verifiedHandler != null) {
                this.verifiedHandler.handle(Future.succeededFuture());
            }
        } else {
            logger.error(String.format("connect to %s:%d failure, cause: %s",
                    options.getDefaultHost(), options.getDefaultPort(), ar.cause().getMessage()));

            if (this.verifiedHandler != null) {
                this.verifiedHandler.handle(Future.failedFuture(ar.cause()));
            }
        }
    }

    private void initChannel(ChannelPipeline pipeline) {
        pipeline.addBefore("handler", "keepAlive",
                new IdleStateHandler(0, options.getKeepAliveInterval(), 0) {
                    @Override
                    protected void channelIdle(ChannelHandlerContext ctx, IdleStateEvent evt) {
                        if (evt.state() == IdleState.WRITER_IDLE) {
                            ping();
                        }
                    }
                });
    }

    @Override
    public XcpControllerClient disconnect() {
        return disconnect(null);
    }

    @Override
    public XcpControllerClient disconnect(Handler<AsyncResult<Void>> disconnectHandler) {
        this.send(new Byebye.Query(this.nextStanzaId()), ar -> {
            synchronized (connectLocker) {
                this.connectedToServer = false;
            }
            this.socket.close();
            if (disconnectHandler != null) {
                disconnectHandler.handle(Future.succeededFuture());
            }
        });
        return this;
    }

    @Override
    public XcpControllerClient send(IQQuery query, Handler<AsyncResult<IQ>> handler) {
        return this.send(query, handler, DEFAULT_QUERY_TIMEOUT);
    }

    /**
     * send iq query to server.
     *
     * @param query   query to send
     * @param handler result handler to call
     * @param timeout timeout(ms)
     * @return controller client
     */
    @Override
    public XcpControllerClient send(IQQuery query, Handler<AsyncResult<IQ>> handler, int timeout) {
        resultHandlers.put(query.id(), new ResultHandler(vertx, logger, query.id(), handler, timeout, resultHandlers::remove));
        this.write(query);
        return this;
    }

    private void onReceived(Buffer buffer) {
        logger.debug("recv: " + buffer.toString());

        try {
            this.handleStanza(stanzaCodec.decode(buffer.toJsonObject()));
        } catch (Exception e) {
            logger.error("recv error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void onEnd(Void event) {
        logger.info("onEnd");
    }

    private void onClosed(Void event) {
        logger.info("onClosed");

        synchronized (connectLocker) {
            connectedToServer = false;
        }

        if (this.closeHandler != null) {
            this.closeHandler.handle(event);
        }
    }

    private void onException(Throwable t) {
        logger.error("onException, cause: " + t.getMessage());

        if (this.exceptionHandler != null) {
            this.exceptionHandler.handle(t);
        }
    }

    private void ping() {
        logger.info("ping");

        this.send(new Ping.Query(nextStanzaId()), ar -> {
            logger.info("pong");

            if (ar.succeeded()) {
            } else {
                logger.error("ping exception: " + ar.cause().getMessage());
            }
        });
    }

    private void write(Stanza stanza) {
        synchronized (writeLocker) {
            String text = stanzaCodec.encode(stanza).encode();
            logger.debug("send: " + text);
            this.socket.write(text);
        }
    }
}