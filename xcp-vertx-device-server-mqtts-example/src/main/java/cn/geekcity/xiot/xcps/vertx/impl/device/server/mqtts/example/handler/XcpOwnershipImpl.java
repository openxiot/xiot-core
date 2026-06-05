package cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpOwnership;
import io.vertx.core.Future;

import java.util.ArrayList;
import java.util.List;

public class XcpOwnershipImpl implements XcpOwnership {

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
}
