package cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example;

import cn.geekcity.xiot.xcp.vertx.ssl.device.server.XcpsDeviceServer;
import cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler.XcpAccessKeyImpl;
import cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler.XcpDeviceEndpointHandlerImpl;
import cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler.XcpDeviceFactoryImpl;
import cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler.XcpOwnershipImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.http.ClientAuth;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import io.vertx.mqtt.MqttServerOptions;

public class Server extends AbstractVerticle {

    private static final String TAG = Server.class.getSimpleName();
    private static final Logger logger = LoggerFactory.getLogger(TAG);
    private XcpsDeviceServer server;

    @Override
    public void start() {
//        MqttServerOptions options = Options.withCertInFile(ClientAuth.NONE);
        MqttServerOptions options = Options.withCertInResources(ClientAuth.REQUIRED);
//        MqttServerOptions options = Options.withoutCert();

        server = XcpsDeviceServer.createMqtt(vertx, options, new XcpAccessKeyImpl(), new XcpOwnershipImpl(), new XcpDeviceFactoryImpl(vertx));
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
