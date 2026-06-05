package cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.tcp;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Byebye;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Hello;
import cn.geekcity.xiot.xcp.stanza.iq.basic.Ping;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerEndpoint;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerServer;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.AbstractXcpControllerServer;
import io.vertx.core.AsyncResult;
import io.vertx.core.Future;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.core.net.NetServer;
import io.vertx.core.net.NetSocket;
import io.vertx.core.net.impl.NetSocketImpl;

/**
 * tcp 端 controller server 实现.
 *
 * @author malongbo
 */
public class XcpControllerServerTcpImpl extends AbstractXcpControllerServer {

    private static final Logger logger = LoggerFactory.getLogger(XcpControllerServerTcpImpl.class .getSimpleName());
    private final NetServer server;
    private final XcpControllerServerTcpOptions options;

    public XcpControllerServerTcpImpl(
            Vertx vertx,
            XcpControllerServerTcpOptions options,
            StanzaCodec codec
    ) {
        super(logger, vertx, codec);

        this.options = options == null ? new XcpControllerServerTcpOptions() : options;
        this.server = vertx.createNetServer(options);

        this.server.exceptionHandler(this::onException);
        this.server.connectHandler(this::onConnect);

        this.addQueryHandler(Hello.METHOD, this::onHello);
        this.addQueryHandler(Byebye.METHOD, this::onByebye);
        this.addQueryHandler(Ping.METHOD, this::onPing);
    }

    @Override
    public XcpControllerServer listen(Handler<AsyncResult<XcpControllerServer>> listenHandler) {
        this.server.listen(options.getPort(), options.getHost(), ar -> {
            if (ar.succeeded()) {
                logger.info(String.format("server listened on %s:%d, and keepalive timeout is %d seconds",
                        options.getHost(), options.getPort(), options.getKeepAliveTimeout()));
            } else {
                logger.error(String.format("server listen on %s:%d failure, cause: %s",
                        options.getHost(), options.getPort(), ar.cause().getMessage()));
            }
            if (listenHandler != null) {
                listenHandler.handle(ar.map(this));
            }
        });
        return this;
    }

    @Override
    public XcpControllerServer listen(int port, Handler<AsyncResult<XcpControllerServer>> listenHandler) {
        this.options.setPort(port);
        return this.listen(listenHandler);
    }

    @Override
    public XcpControllerServer listen(String host, int port, Handler<AsyncResult<XcpControllerServer>> listenHandler) {
        this.options.setHost(host).setPort(port);
        return this.listen(listenHandler);
    }

    @Override
    public int actualPort() {
        return server.actualPort();
    }

    @Override
    public Future<Void> close() {
        return this.server.close();
    }

    private void onConnect(NetSocket so) {
        NetSocketImpl socket = (NetSocketImpl) so;
        initKeepAlive(socket.channelHandlerContext().pipeline(), options.getKeepAliveTimeout());

        XcpControllerEndpoint endpoint = new XcpControllerEndpointTcpImpl(vertx, socket, stanzaCodec, "null")
                .closeHandler(this::onClose)
                .exceptionHandler(this::onException)
                .inactiveHandler(this::onInactive)
                .queryHandler(this::handleQuery);

        this.onActive(endpoint);
    }
}