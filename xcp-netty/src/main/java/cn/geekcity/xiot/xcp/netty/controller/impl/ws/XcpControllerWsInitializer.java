package cn.geekcity.xiot.xcp.netty.controller.impl.ws;

import cn.geekcity.xiot.xcp.netty.controller.impl.XcpControllerOptions;
import io.netty.channel.*;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketClientCompressionHandler;
import io.netty.handler.timeout.IdleStateHandler;

/**
 * @author ouyang
 */
public class XcpControllerWsInitializer extends ChannelInitializer<SocketChannel> {

    private final XcpControllerOptions options;
    private final XcpControllerWsHandler handler;

    /**
     * construct initializer for controller
     * @param options options
     * @param handler controller handler
     */
    public XcpControllerWsInitializer(XcpControllerOptions options, XcpControllerWsHandler handler) {
        this.options = options;
        this.handler = handler;
    }

    @Override
    protected void initChannel(SocketChannel ch) {
        ChannelPipeline p = ch.pipeline();

        p.addLast(
                new HttpClientCodec(),
                new HttpObjectAggregator(options.getMaxMessageSize()),
                WebSocketClientCompressionHandler.INSTANCE,
                new IdleStateHandler(options.getKeepAliveTimeSeconds(), 0, 0),
                handler);
    }
}
