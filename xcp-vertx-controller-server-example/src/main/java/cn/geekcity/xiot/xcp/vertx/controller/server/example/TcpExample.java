package cn.geekcity.xiot.xcp.vertx.controller.server.example;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerServer;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.tcp.XcpControllerServerTcpOptions;
import io.vertx.core.Promise;

import java.util.concurrent.TimeUnit;

/**
 * example controller server over tcp.
 *
 * @author malongbo
 */
public class TcpExample extends AbstractExample {

    @Override
    public void start(Promise<Void> startPromise) {
        XcpControllerServerTcpOptions options = new XcpControllerServerTcpOptions();
        options.setHost("127.0.0.1");
        options.setPort(9090);
        // keepalive 超时时间
        options.setKeepAliveTimeout(60);
        // 超时时间单位: 秒
        options.setIdleTimeoutUnit(TimeUnit.SECONDS);

        server = XcpControllerServer.createTcp(vertx, options, StanzaCodec.getInstance());

        super.start(startPromise);
    }
}