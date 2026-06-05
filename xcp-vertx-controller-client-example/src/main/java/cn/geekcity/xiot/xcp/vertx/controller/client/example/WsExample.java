package cn.geekcity.xiot.xcp.vertx.controller.client.example;

import cn.geekcity.xiot.spec.constant.Constant;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.XcpControllerClient;
import cn.geekcity.xiot.xcp.vertx.ssl.controller.client.impl.ws.XcpControllerClientWsOptions;
import io.vertx.core.Promise;

import java.util.concurrent.TimeUnit;


/**
 * example controller client over websocket.
 *
 * @author malongbo
 */
public class WsExample extends AbstractExample {

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        XcpControllerClientWsOptions options = new XcpControllerClientWsOptions();
        options.setDefaultPort(9090);
        options.setDefaultHost("127.0.0.1");
        options.setDefaultWebsocketUri(Constant.CONTROLLER_URI);
        options.setKeepAliveInterval(50);
        options.setIdleTimeoutUnit(TimeUnit.SECONDS);

        client = XcpControllerClient.createWs(vertx, options, StanzaCodec.getInstance());
        super.start(startPromise);
    }
}
