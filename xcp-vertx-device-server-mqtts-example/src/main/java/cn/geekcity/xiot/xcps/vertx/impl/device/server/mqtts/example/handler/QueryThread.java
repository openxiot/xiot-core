package cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler;

import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceEndpoint;

public class QueryThread implements Runnable {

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
