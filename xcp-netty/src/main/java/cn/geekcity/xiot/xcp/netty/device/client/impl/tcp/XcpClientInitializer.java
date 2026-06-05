package cn.geekcity.xiot.xcp.netty.device.client.impl.tcp;

import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.netty.common.codec.StanzaDecoder;
import cn.geekcity.xiot.xcp.netty.common.codec.StanzaEncoder;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientHandler;
import cn.geekcity.xiot.xcp.netty.device.client.impl.XcpClientOptions;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.json.JsonObjectDecoder;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;

/**
 * XcpClientInitializer
 */
public class XcpClientInitializer extends ChannelInitializer<SocketChannel> {

    private final XcpClientOptions options;
    private final XcpClientHandler handler;
    private final StanzaCodec codec;

    /**
     * construct client initializer
     * @param options client options
     * @param handler client handler
     */
    public XcpClientInitializer(XcpClientOptions options, XcpClientHandler handler) {
        this.options = options;
        this.handler = handler;
        this.codec = new StanzaCodec();
    }

    @Override
    protected void initChannel(SocketChannel channel) {
        ChannelPipeline p = channel.pipeline();

        p.addLast("xcpEncoder", StanzaEncoder.getInstance(codec));
        p.addLast("jsonDecoder", new JsonObjectDecoder(options.getMaxMessageSize()));
        p.addLast("xcpDecoder", new StanzaDecoder(codec));
        p.addLast("idle", new IdleStateHandler(options.getIdleTimeSeconds(), 0, 0));
        p.addLast("keepAlive", new ChannelDuplexHandler() {
            @Override
            public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {

                if (evt instanceof IdleStateEvent) {
                    IdleStateEvent e = (IdleStateEvent) evt;
                    if (e.state() == IdleState.READER_IDLE) {
                        ctx.close();
                    }
                }
            }
        });
        p.addLast(new SimpleChannelInboundHandler<Stanza>(){
            @Override
            public void channelActive(ChannelHandlerContext ctx) throws Exception {
                System.out.println("channelActive");
                super.channelActive(ctx);
                handler.onConnected();
            }

            @Override
            public void channelInactive(ChannelHandlerContext ctx) throws Exception {
                System.out.println("channelInactive");
                super.channelInactive(ctx);
                handler.onDisconnected();
            }

            @Override
            protected void channelRead0(ChannelHandlerContext ctx, Stanza msg) {
                System.out.println("channelRead0");
                handler.handleStanza(msg);
                handler.handleDataFinished();
            }
        });
    }
}
