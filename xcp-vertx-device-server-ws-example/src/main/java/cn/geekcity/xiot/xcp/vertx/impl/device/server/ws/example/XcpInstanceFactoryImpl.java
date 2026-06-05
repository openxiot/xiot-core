package cn.geekcity.xiot.xcp.vertx.impl.device.server.ws.example;

import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceFactory;
import cn.geekcity.xiot.xcp.vertx.impl.device.server.ws.example.utils.ResourceUtils;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.codec.vertx.image.DeviceImageCodec;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.utils.future.FutureMerger;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XcpInstanceFactoryImpl implements XcpDeviceFactory {

    private static final Logger logger = LoggerFactory.getLogger(XcpInstanceFactoryImpl.class);

    XcpInstanceFactoryImpl(Vertx vertx) {
    }

    @Override
    public Future<DeviceImage> newInstance(String did, Summary summary) {
        return getInstance(did, summary);
    }

    @Override
    public Future<List<DeviceImage>> newInstances(List<Device> children) {
        if (children.size() > 0) {
            return FutureMerger.merge(children.stream()
                    .map(x -> newInstance(x.did(), x.summary()))
                    .collect(Collectors.toList()));
        } else {
            return Future.succeededFuture(new ArrayList<>());
        }
    }

    private Future<DeviceImage> getInstance(String did, Summary summary) {
        Promise<DeviceImage> promise = Promise.promise();

        try {
            String file = "/" + summary.type().toString().replace(":", "_") + ".json";
            logger.info("getInstance: {}", file);
            JsonObject object = ResourceUtils.getObject(this, file);
            promise.complete(DeviceImageCodec.decode(object).did(did).summary(summary));
        } catch (IOException e) {
            e.printStackTrace();
            promise.fail("get instance failed: " + e.getMessage());
        }

        return promise.future();
    }
}
