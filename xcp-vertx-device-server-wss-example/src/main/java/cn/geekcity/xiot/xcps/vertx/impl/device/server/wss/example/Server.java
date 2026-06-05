package cn.geekcity.xiot.xcps.vertx.impl.device.server.wss.example;

import cn.geekcity.xiot.xcp.vertx.ssl.device.server.XcpsDeviceServer;
import cn.geekcity.xiot.xcps.vertx.impl.device.server.wss.example.handler.XcpAccessKeyImpl;
import cn.geekcity.xiot.xcps.vertx.impl.device.server.wss.example.handler.XcpDeviceEndpointHandlerImpl;
import cn.geekcity.xiot.xcps.vertx.impl.device.server.wss.example.handler.XcpDeviceFactoryImpl;
import cn.geekcity.xiot.xcps.vertx.impl.device.server.wss.example.handler.XcpOwnershipImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.http.ClientAuth;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

public class Server extends AbstractVerticle {

    private static final String TAG = Server.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);
    private XcpsDeviceServer server;

    @Override
    public void start() {
//        HttpServerOptions options = Options.withCertInFile(ClientAuth.NONE); // 不要求客户端提供证书;
        HttpServerOptions options = Options.withCertInResources(ClientAuth.REQUIRED); // 要求客户端必须提供证书;
//        HttpServerOptions options = Options.withoutCert();

        server = XcpsDeviceServer.createWs(vertx, options, new XcpAccessKeyImpl(), new XcpOwnershipImpl(), new XcpDeviceFactoryImpl(vertx));
        server.deviceEndpointHandler(new XcpDeviceEndpointHandlerImpl()).listen(ar -> {
            if (ar.succeeded()) {
                logger.info("XCP server is listening on port " + server.actualPort());
            } else {
                logger.error("Error on starting the server: " + ar.cause().getMessage());
            }
        });
    }

    @Override
    public void stop() throws Exception {
        server.close(ar -> {
            if (ar.succeeded()) {
                logger.info("Server is now closed");
            } else {
                logger.error("close failed");
            }
        });
    }
}
