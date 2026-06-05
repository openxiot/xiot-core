package cn.geekcity.xiot.xcp.netty.controller.impl.ws;

import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import cn.geekcity.xiot.xcp.stanza.iq.IQError;
import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.xcp.netty.controller.XcpController;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpAsyncHandler;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.netty.controller.impl.XcpControllerHandler;
import cn.geekcity.xiot.xcp.netty.controller.impl.XcpControllerOptions;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshaker;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshakerFactory;
import io.netty.handler.codec.http.websocketx.WebSocketVersion;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author ouyang
 */
public class XcpControllerWsImpl implements XcpController, XcpControllerHandler {

    private static final String TAG = "XcpControllerWsImpl";
    private final XcpControllerOptions options;
    private final EventLoopGroup loopGroup;
    private ChannelFuture f;
    private XcpCompletedHandler<Void> connectHandler;
    private XcpAsyncHandler<Void> closeHandler;
    private final Map<String, XcpAsyncHandler<IQQuery>> queryHandlers = new HashMap<>();
    private final Map<String, XcpCompletedHandler<IQResult>> resultHandlers = new HashMap<>();
    private final String messageIdBase = UUID.randomUUID().toString();
    private long messageId = 1;

    /**
     * construct controller
     * @param options options
     */
    public XcpControllerWsImpl(XcpControllerOptions options) {
        this.options = options;
        this.loopGroup = new NioEventLoopGroup();
    }

    @Override
    public XcpController connect(String host, int port, XcpCompletedHandler<Void> handler) {
        System.out.println("connect: " + host + ":" + port);
        this.connectHandler = handler;
//        this.doConnect(host, port);
        return this;
    }

//    private void doConnect(String host, int port) {
//        Bootstrap bootstrap = new Bootstrap();
//        bootstrap.group(loopGroup);
//        bootstrap.channel(OioSocketChannel.class);
//        bootstrap.handler(new XcpControllerWsInitializer(options, new XcpControllerWsHandler(this)));
//        f = bootstrap.connect(host, port);
//    }

    private void doConnect(String host, int port, String path) throws URISyntaxException {
        URI uri = new URI("ws", null, host, port, path, null, null);

        WebSocketClientHandshaker handshaker = WebSocketClientHandshakerFactory.newHandshaker(uri, WebSocketVersion.V13,
                null, true, new DefaultHttpHeaders());
        XcpControllerWsHandler handler = new XcpControllerWsHandler(handshaker, this);

        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(loopGroup);
        bootstrap.channel(NioSocketChannel.class);
        bootstrap.handler(new XcpControllerWsInitializer(options, handler));
        f = bootstrap.connect(host, port);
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
        System.out.println("addQueryHandler: " + method);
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
    public void onConnected() {
        this.connectHandler.onSucceeded(null);
    }

    @Override
    public void onDisconnected() {
    }

    @Override
    public void onStanza(Stanza message) {
        if (message instanceof IQ) {
            IQ iq = (IQ) message;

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
                    System.out.println("invalid iq message: " + iq.type());
                    break;
            }
        }
    }

    @Override
    public void onIdle() {
        Ping.Query query = new Ping.Query(nextId());
        System.out.println("ping: " + query.id());

        this.sendQuery(query, new XcpCompletedHandler<IQResult>() {
            @Override
            public void onSucceeded(IQResult value) {
                Ping.Result result = (Ping.Result) value;
                System.out.println("pong: " + result.id());
            }

            @Override
            public void onFailed(IotError e) {
                System.out.println("send ping failed: " + e.toString());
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

    private void write(IQ message) {
        synchronized (this) {
            f.channel().writeAndFlush(message);
        }
    }
}
