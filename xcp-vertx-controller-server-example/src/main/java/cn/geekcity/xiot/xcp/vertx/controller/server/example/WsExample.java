package cn.geekcity.xiot.xcp.vertx.controller.server.example;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.XcpControllerServer;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.server.impl.ws.XcpControllerServerWsOptions;
import io.vertx.core.Promise;

import java.util.concurrent.TimeUnit;

/**
 * example controller server over websocket.
 *
 * @author malongbo
 */
public class WsExample extends AbstractExample {

    @Override
    public void start(Promise<Void> startPromise) {
        XcpControllerServerWsOptions options = new XcpControllerServerWsOptions();
        options.setHost("127.0.0.1");
        options.setPort(9090);
        options.setIdleTimeoutUnit(TimeUnit.SECONDS);
        options.setKeepAliveTimeout(60);

        server = XcpControllerServer.createWs(vertx, null, options, StanzaCodec.getInstance(), null);
        super.start(startPromise);
    }
}
