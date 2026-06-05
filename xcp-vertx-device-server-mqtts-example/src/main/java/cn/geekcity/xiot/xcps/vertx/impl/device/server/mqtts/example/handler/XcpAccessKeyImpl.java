package cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler;

import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpAccessKey;
import io.vertx.core.Future;

public class XcpAccessKeyImpl implements XcpAccessKey {

    @Override
    public Future<String> get(String did) {
        return Future.succeededFuture("xxxxxxxxxxxx");
    }

    @Override
    public Future<Void> set(String stanzaId, String did, String key) {
        return Future.succeededFuture();
    }

}
