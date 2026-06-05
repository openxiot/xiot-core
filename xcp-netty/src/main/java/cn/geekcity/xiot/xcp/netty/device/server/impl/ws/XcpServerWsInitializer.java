package cn.geekcity.xiot.xcp.netty.device.server.impl.ws;

import cn.geekcity.xiot.spec.constant.Constant;
import cn.geekcity.xiot.xcp.netty.device.server.impl.XcpServerOptions;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketServerCompressionHandler;
import io.netty.handler.timeout.IdleStateHandler;

/**
 * @author ouyang
 */
public class XcpServerWsInitializer extends ChannelInitializer<SocketChannel> {

    private final XcpServerOptions options;
    private final XcpServerWsHandler handler;

    /**
     * construct server initializer (websocket)
     * @param options server options
     * @param handler server handler
     */
    public XcpServerWsInitializer(XcpServerOptions options, XcpServerWsHandler handler) {
        this.options = options;
        this.handler = handler;
    }

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
//        if (sslCtx != null) {
//            pipeline.addLast(sslCtx.newHandler(ch.alloc()));
//        }

        pipeline.addLast(new HttpServerCodec());
        pipeline.addLast(new HttpObjectAggregator(options.getMaxMessageSize()));
        pipeline.addLast(new WebSocketServerCompressionHandler());
        pipeline.addLast(new WebSocketServerProtocolHandler(Constant.ENDPOINT_URI, null, true));
        pipeline.addLast(new IdleStateHandler(options.getKeepAliveTimeSeconds(), 0, 0));
        pipeline.addLast(this.handler);

//        pipeline.addLast(new XcpServerWsHandler(XcpConstant.ENDPOINT_URI));
//        pipeline.addLast(new WebSocketFrameHandler());
    }
}
