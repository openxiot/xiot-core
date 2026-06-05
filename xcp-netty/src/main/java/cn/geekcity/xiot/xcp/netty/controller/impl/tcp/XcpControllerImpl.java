package cn.geekcity.xiot.xcp.netty.controller.impl.tcp;

import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.netty.controller.XcpController;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.netty.controller.impl.XcpControllerOptions;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * XcpControllerImpl
 */
public class XcpControllerImpl extends SimpleChannelInboundHandler<Stanza> implements XcpController {

    private static final String TAG = "XcpControllerImpl";
    private final Logger logger;
    private final XcpControllerOptions options;

    private final EventLoopGroup loopGroup;
    private ChannelFuture f;
    private XcpCompletedHandler<Void> connectHandler;
    private XcpAsyncHandler<Void> closeHandler;
    private final Map<String, XcpAsyncHandler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, XcpCompletedHandler<IQResult>> resultHandlers = new HashMap<>();
    private long messageId = 1;
    private final String messageIdBase = UUID.randomUUID().toString();

    /**
     * construct controller
     * @param logger logger
     * @param options options
     */
    public XcpControllerImpl(Logger logger, XcpControllerOptions options) {
        this.logger = logger;
        this.options = options;
        this.loopGroup = new NioEventLoopGroup();
    }

    @Override
    public XcpController connect(String host, int port, XcpCompletedHandler<Void> handler) {
        logger.debug(TAG, "connect: " + host + ":" + port);
        this.connectHandler = handler;
        this.doConnect(host, port);
        return this;
    }

    @Override
    public XcpController disconnect(final XcpCompletedHandler<Void> handler) {
        this.sendQuery(new Byebye.Query(this.nextId()), new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
                f.channel().close();

                if (handler != null) {
                    handler.onSucceeded(null);
                }
            }

            @Override
            public void onFailed(IotError e) {
                e.printStackTrace();

                if (handler != null) {
                    handler.onFailed(e);
                }
            }
        });

        return this;
    }

    @Override
    public XcpController closeHandler(XcpAsyncHandler<Void> handler) {
        this.closeHandler = handler;
        return this;
    }

    @Override
    public XcpController addQueryHandler(String method, XcpAsyncHandler<IQQuery> handler) {
        logger.debug(TAG, "addQueryHandler: " + method);
        queryHandlers.put(method, handler);
        return this;
    }

    @Override
    public XcpController sendQuery(IQQuery query, XcpCompletedHandler<IQResult> handler) {
        this.write(query);
        resultHandlers.put(query.id(), handler);
        return this;
    }

    @Override
    public XcpController sendResult(IQResult result) {
        this.write(result);
        return this;
    }

    @Override
    public XcpController sendError(IQError error) {
        this.write(error);
        return this;
    }

    @Override
    public String nextId() {
        return messageIdBase + "#"+ messageId++;
    }

    @Override
    public void channelRegistered(ChannelHandlerContext ctx) {
        logger.debug("channelRegistered");
    }

    @Override
    public void channelUnregistered(ChannelHandlerContext ctx) {
        logger.debug("channelUnregistered");
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        logger.debug(TAG, "channelActive");
//        handler.onConnected();
        this.connectHandler.onSucceeded(null);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        logger.debug(TAG, "channelInactive");
//        handler.onDisconnected();
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Stanza msg) {
        logger.debug(TAG, "channelRead0");
        onStanza(msg);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent e = (IdleStateEvent) evt;
            logger.debug("userEventTriggered: " + e);
            if (e.state() == IdleState.READER_IDLE) {
                onReaderIdle();
            }
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logger.debug("exceptionCaught: " + cause.getMessage());

        cause.printStackTrace();
    }

    private void doConnect(String host, int port) {
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(loopGroup);
        bootstrap.channel(NioSocketChannel.class);
        bootstrap.handler(new XcpControllerInitializer(options, this));
        f = bootstrap.connect(host, port);
    }

    private void onStanza(Stanza stanza) {
        if (stanza instanceof IQ) {
            IQ iq = (IQ) stanza;

            switch (iq.type()) {
                case ERROR:
                    handle((IQError) iq);
                    break;

                case RESULT:
                    handle((IQResult) iq);
                    break;

                case QUERY:
                    handle((IQQuery) iq);
                    break;

                default:
                    logger.debug("invalid iq message: " + iq.type());
                    break;
            }
        }
    }

    private void onReaderIdle() {
        Ping.Query query = new Ping.Query(nextId());
        logger.debug("ping: " + query.id());

        this.sendQuery(query, new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
                Ping.Result result = (Ping.Result) value;
                logger.debug("pong: " + result.id());
            }

            @Override
            public void onFailed(IotError e) {
                logger.debug("send ping failed: " + e.toString());
                f.channel().close();
            }
        });
    }

    private void handle(IQQuery query) {
        XcpAsyncHandler<IQQuery> handler = queryHandlers.get(query.method());
        if (handler != null) {
            handler.handle(query);
        } else {
            this.sendError(query.error(Status.INTERNAL_ERROR, "Query Handler not found"));
        }
    }

    private void handle(IQResult result) {
        XcpCompletedHandler<IQResult> handler = resultHandlers.get(result.id());
        if (handler != null) {
            handler.onSucceeded(result);
            resultHandlers.remove(result.id());
        }
    }

    private void handle(IQError error) {
        XcpCompletedHandler<IQResult> handler = resultHandlers.get(error.id());
        if (handler != null) {
            handler.onFailed(new IotError(error.status(), error.description()));
            resultHandlers.remove(error.id());
        }
    }

    private void write(IQ iq) {
        synchronized (this) {
            f.channel().writeAndFlush(iq);
        }
    }
}
