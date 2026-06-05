package cn.geekcity.xiot.xcp.netty.controller.impl.tcp;

import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.netty.common.codec.StanzaDecoder;
import cn.geekcity.xiot.xcp.netty.common.codec.StanzaEncoder;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.netty.controller.impl.XcpControllerOptions;
import io.netty.channel.*;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.json.JsonObjectDecoder;
import io.netty.handler.timeout.IdleStateHandler;

/**
 * XcpControllerInitializer
 */
public class XcpControllerInitializer extends ChannelInitializer<SocketChannel> {

    private final XcpControllerOptions options;
    private final SimpleChannelInboundHandler<Stanza> handler;
    private final StanzaCodec codec;

    /**
     * construct initializer for controller
     * @param options options
     * @param handler controller handler
     */
    public XcpControllerInitializer(XcpControllerOptions options, SimpleChannelInboundHandler<Stanza> handler) {
        this.options = options;
        this.handler = handler;
        this.codec = new StanzaCodec();
    }

    @Override
    protected void initChannel(SocketChannel ch) {
        ChannelPipeline p = ch.pipeline();

        p.addLast("stanzaEncoder", StanzaEncoder.getInstance(codec));
        p.addLast("jsonDecoder", new JsonObjectDecoder(options.getMaxMessageSize()));
        p.addLast("stanzaDecoder", new StanzaDecoder(codec));
        p.addLast("idle", new IdleStateHandler(options.getKeepAliveTimeSeconds(), 0, 0));
        p.addLast(handler);
    }
}
