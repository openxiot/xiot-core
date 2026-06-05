package cn.geekcity.xiot.xcp.netty.device.client.impl.ws;

import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientOptions;
import io.netty.channel.*;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketClientCompressionHandler;
import io.netty.handler.timeout.IdleStateHandler;

/**
 * @author ouyang
 */
public class XcpClientWsInitializer extends ChannelInitializer<SocketChannel> {

    private final XcpClientOptions options;
    private final XcpClientWsHandler handler;

    /**
     * construct initializer
     * @param options client options
     * @param handler client handler
     */
    public XcpClientWsInitializer(XcpClientOptions options, XcpClientWsHandler handler) {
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
                new IdleStateHandler(options.getIdleTimeSeconds(), 0, 0),
                handler
        );
    }
}
