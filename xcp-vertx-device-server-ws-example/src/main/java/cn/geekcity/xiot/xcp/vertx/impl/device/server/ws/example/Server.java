package cn.geekcity.xiot.xcp.vertx.impl.device.server.ws.example;

import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.operation.EventOperation;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.xcp.vertx.common.device.server.*;
import cn.geekcity.xiot.xcp.vertx.keypair.device.server.*;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Server extends AbstractVerticle implements XcpDeviceEndpointHandler, XcpAccessKey, XcpOwnership {

    private XcpDeviceServer xcpDeviceServer;

    @Override
    public void start() throws Exception {
        HttpServerOptions options = new HttpServerOptions();
        options.setIdleTimeout(70);
        options.setIdleTimeoutUnit(TimeUnit.SECONDS);
        options.setPort(9090);
        options.setSsl(false);
        options.setMaxWebSocketFrameSize(1024 * 1024 * 2);  // 2M
        options.setMaxWebSocketMessageSize(1024 * 1024 * 2 * 4);    // 8M

        Logger logger = LoggerFactory.getLogger("server");
        XcpLTPKGetterImpl ltpk = new XcpLTPKGetterImpl();
        XcpDeviceServerCipher cipher = XcpDeviceServerCipher.create(ltpk.getServerSeed(), ltpk);
        XcpDeviceFactory factory = new XcpInstanceFactoryImpl(vertx);

        xcpDeviceServer = XcpDeviceServer.createWs(vertx, options, cipher, this, this, factory, XcpControllerType.HTTP);

        xcpDeviceServer.deviceEndpointHandler(this).listen(ar -> {
            if (ar.succeeded()) {
                System.out.println("XCP server is listening on port " + xcpDeviceServer.actualPort());
            } else {
                System.err.println("Error on starting the server" + ar.cause().getMessage());
            }
        });
    }

    @Override
    public void stop() throws Exception {
        xcpDeviceServer.close(ar -> {
            if (ar.succeeded()) {
                System.out.println("Server is now closed");
            } else {
                System.out.println("close failed");
            }
        });
    }

    @Override
    public Future<Void> onActive(XcpDeviceEndpoint endpoint) {
        new QueryThread(endpoint);
        return Future.succeededFuture();
    }

    @Override
    public void onInactive(XcpDeviceEndpoint endpoint) {
        System.out.println("onInactive\n");
    }

    @Override
    public void online(XcpDeviceEndpoint endpoint, DeviceImage device, String stanzaId) {

    }

    @Override
    public void offline(XcpDeviceEndpoint endpoint, DeviceImage device, String stanzaId) {

    }

    @Override
    public Future<Void> onChildrenActive(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {
        return Future.succeededFuture();
    }

    @Override
    public Future<Void> onChildrenInactive(XcpDeviceEndpoint endpoint, DeviceImage root, String stanzaId) {
        return Future.succeededFuture();
    }

    @Override
    public void onChildrenAdded(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {

    }

    @Override
    public void onChildrenRemoved(XcpDeviceEndpoint endpoint, List<DeviceImage> children, String stanzaId) {

    }

    @Override
    public void onPropertiesChanged(XcpDeviceEndpoint endpoint, List<PropertyOperation> properties, String stanzaId) {

    }

    @Override
    public void onEventOccurred(XcpDeviceEndpoint endpoint, EventOperation event, String stanzaId) {

    }

    @Override
    public void onSummaryChanged(XcpDeviceEndpoint endpoint, String did, Summary summary, String stanzaId) {

    }

    @Override
    public void onAccessKeyChanged(XcpDeviceEndpoint endpoint, String did, String accessKey, String stanzaId) {

    }

    @Override
    public Future<String> get(String did) {
        return Future.succeededFuture("xxxxxxxxxxxx");
    }

    @Override
    public Future<Void> set(String stanzaId, String did, String key) {
        return Future.succeededFuture();
    }

    @Override
    public Future<List<DeviceOwner>> getOwners(String did) {
        return Future.succeededFuture(new ArrayList<>());
    }

    @Override
    public Future<Void> addOwner(String did, DeviceOwner owner) {
        return Future.succeededFuture();
    }

    @Override
    public Future<Void> removeOwner(String did, DeviceOwner owner) {
        return Future.succeededFuture();
    }

    private static class QueryThread implements Runnable {

        private final XcpDeviceEndpoint endpoint;
        private final Thread thread;

        public QueryThread(XcpDeviceEndpoint endpoint) {
            this.endpoint = endpoint;
            this.thread = new Thread(this);
            this.thread.start();
        }

        @Override
        public void run() {
            try {
                Thread.sleep(1000 * 3);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

//            endpoint.send(new Initialize.Query(endpoint.nextId(), "2.0", "device-type"), ar -> {
//                if (ar.succeeded()) {
//                    Initialize.Result result = (Initialize.Result) ar.result();
//                    System.out.println(String.format("XcpSetVersion.Query Result[%d]", result.id()));
//                }
//                else {
//                    System.out.println(ar.cause().toString());
//                }
//            });
        }
    }
}
