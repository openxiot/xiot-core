package cn.geekcity.xiot.xcp.vertx.controller.client.example;

import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.XcpControllerClient;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.tcp.XcpControllerClientTcpOptions;
import io.vertx.core.Promise;

import java.util.concurrent.TimeUnit;

/**
 * example controller client over tcp.
 *
 * @author malongbo
 */
public class TcpExample extends AbstractExample {

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        XcpControllerClientTcpOptions options = new XcpControllerClientTcpOptions();
        options.setDefaultHost("127.0.0.1");
        options.setDefaultPort(9090);
        options.setKeepAliveInterval(50);
        options.setIdleTimeoutUnit(TimeUnit.SECONDS);

        client = XcpControllerClient.createTcp(vertx, options, StanzaCodec.getInstance());
        super.start(startPromise);
    }
}
