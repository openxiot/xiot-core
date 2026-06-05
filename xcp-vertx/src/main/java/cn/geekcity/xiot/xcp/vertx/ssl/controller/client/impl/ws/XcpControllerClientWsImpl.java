package cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.ws;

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
import io.vertx.core.http.HttpHeaders;
import io.vertx.core.http.WebSocket;
import io.vertx.core.http.WebSocketConnectOptions;
import io.vertx.core.http.impl.WebSocketImpl;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

/**
 * WebSocket 端 Controller Client 实现.
 *
 * @author malongbo
 */
public class XcpControllerClientWsImpl extends AbstractXcpControllerClient {

    private static final Logger logger = LoggerFactory.getLogger(XcpControllerClientWsImpl.class.getSimpleName());

    /**
     * 默认的发送 iq query 消息后接收 result 的超时时间. 单位毫秒
     */
    private static final int DEFAULT_QUERY_TIMEOUT = 10 * 1000;

    private WebSocketImpl socket;
    private final XcpControllerClientWsOptions options;

    private Handler<AsyncResult<IQ>> verifiedHandler;

    private final Object connectLocker = new Object();
    private final Object writeLocker = new Object();

    public XcpControllerClientWsImpl(Vertx vertx, XcpControllerClientWsOptions options, StanzaCodec codec) {
        super(logger, vertx, codec);
        this.options = options == null ? new XcpControllerClientWsOptions() : options;
    }

    @Override
    public XcpControllerClient connect(String token, Handler<AsyncResult<IQ>> verifiedHandler) {
        logger.info(String.format("start connect to server %s:%d%s",
                options.getDefaultHost(), options.getDefaultPort(), options.getDefaultWebsocketUri()));

        this.verifiedHandler = verifiedHandler;

        if (this.connectedToServer) {
            logger.warn("already connected to server, you do not need to connect again!");
            return this;
        }

//        vertx.createHttpClient(this.options)
//                .webSocket(options.getDefaultPort(), options.getDefaultHost(), options.getDefaultWebsocketUri(), this::onHandshake);

        WebSocketConnectOptions wsOptions = new WebSocketConnectOptions();
        wsOptions.setHost(options.getDefaultHost());
        wsOptions.setPort(options.getDefaultPort());
        wsOptions.setURI(options.getDefaultWebsocketUri());
        wsOptions.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);

        vertx.createHttpClient(this.options)
                .webSocket(wsOptions, this::onHandshake);

        return this;
    }

    private void onHandshake(AsyncResult<WebSocket> ar) {
        if (ar.succeeded()) {
            synchronized (connectLocker) {
                this.connectedToServer = true;
            }

            this.socket = (WebSocketImpl) ar.result();
            this.initChannel(this.socket.channelHandlerContext().pipeline());

            this.socket.closeHandler(this::onClose);
            this.socket.exceptionHandler(this::onException);
            this.socket.handler(this::onReceived);
            this.socket.endHandler(this::onEnd);

            if (this.verifiedHandler != null) {
                this.verifiedHandler.handle(Future.succeededFuture());
            }

            logger.info(String.format("connected to %s:%d:%s, and keepalive interval is %d seconds",
                    options.getDefaultHost(), options.getDefaultPort(), options.getDefaultWebsocketUri(), options.getKeepAliveInterval()));
        } else {
            logger.error(String.format("connect to %s:%d%s failure, cause: %s",
                    options.getDefaultHost(), options.getDefaultPort(), options.getDefaultWebsocketUri(), ar.cause().getMessage()));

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
        return this.disconnect(null);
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

    private void onClose(Void event) {
        logger.info("onClose");

        synchronized (connectLocker) {
            this.connectedToServer = false;
        }

        if (this.closeHandler != null) {
            this.closeHandler.handle(event);
        }
    }

    private void onEnd(Void event) {
        logger.info("onEnd");
    }

    private void onException(Throwable cause) {
        if (this.exceptionHandler != null) {
            this.exceptionHandler.handle(cause);
        }
    }

    /**
     * controller server only need to process iq query message.
     *
     * @param buffer socket message content
     */
    private void onReceived(Buffer buffer) {
        logger.info("recv: " + buffer.toString());

        try {
            this.handleStanza(stanzaCodec.decode(buffer.toJsonObject()));
        } catch (Exception e) {
            logger.error("onSocketReceived error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public XcpControllerClient send(IQQuery query, Handler<AsyncResult<IQ>> handler) {
        return this.send(query, handler, DEFAULT_QUERY_TIMEOUT);
    }

    /**
     * send iq query message.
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

    private void write(Stanza stanza) {
        synchronized (writeLocker) {
            String text = stanzaCodec.encode(stanza).encode();
            logger.info("send: " + text);

            try {
                this.socket.writeFinalTextFrame(text);
            } catch (Exception e) {
                logger.error("write text frame failure, cause: " + e.getMessage());
            }
        }
    }

    private void ping() {
        logger.info("ping");

        this.send(new Ping.Query(this.nextStanzaId()), ar -> {
            if (ar.succeeded()) {
                logger.info("pong");
            } else {
                logger.error("ping exception: " + ar.cause().getMessage());
            }
        });
    }
}
