package cn.geekcity.xiot.xcp.netty.device.server.impl.ws;

import cn.geekcity.xiot.xcp.stanza.iq.IQQuery;
import cn.geekcity.xiot.xcp.stanza.iq.IQResult;
import cn.geekcity.xiot.xcp.netty.device.server.XcpDeviceFactory;
import cn.geekcity.xiot.xcp.netty.device.server.XcpEndpointHandler;
import cn.geekcity.xiot.xcp.netty.device.server.XcpServer;
import cn.geekcity.xiot.xcp.netty.device.server.XcpServerCipher;
import cn.geekcity.xiot.xcp.netty.common.handler.XcpCompletedHandler;
import cn.geekcity.xiot.xcp.netty.device.server.impl.XcpServerOptions;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

import java.net.InetSocketAddress;

/**
 * @author ouyang
 */
public class XcpServerWsImpl implements XcpServer {

    private static final String TAG = "HttpServer";
    private final XcpServerWsHandler handler;
    private final XcpServerOptions options;
    private boolean started;
    private final ServerBootstrap sb;
    private ChannelFuture future;

    /**
     * construct server
     * @param id server id
     * @param options server options
     * @param factory device factory
     * @param cipher service cipher
     * @param handler endpoint handler
     */
    public XcpServerWsImpl(String id,
                           XcpServerOptions options,
                           XcpDeviceFactory factory,
                           XcpServerCipher cipher,
                           XcpEndpointHandler handler) {
        this.handler = new XcpServerWsHandler(id, factory, cipher, handler);
        this.options = options;
        this.sb = new ServerBootstrap();
        this.sb.group(new NioEventLoopGroup())
                .channel(NioServerSocketChannel.class)
                .option(ChannelOption.SO_BACKLOG, 64)
                .handler(new LoggingHandler(LogLevel.INFO))
                .childHandler(new XcpServerWsInitializer(options, this.handler));
    }

    @Override
    public XcpServer listen() {
        return listen(options.getPort());
    }

    @Override
    public XcpServer listen(int port) {
        try {
            future = sb.bind(port).sync();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        return this;
    }

    @Override
    public int actualPort() {
        if (future != null) {
            InetSocketAddress a = (InetSocketAddress) future.channel().localAddress();
            return a.getPort();
        } else {
            return 0;
        }
    }

    @Override
    public void close() {
        if (future != null) {
            future.channel().close();
        }
    }

    @Override
    public void execute(IQQuery query, XcpCompletedHandler<IQResult> handler) {
        this.handler.execute(query, handler);
    }
}
