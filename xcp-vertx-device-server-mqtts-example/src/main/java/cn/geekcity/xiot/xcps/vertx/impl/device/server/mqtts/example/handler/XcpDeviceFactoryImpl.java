package cn.geekcity.xiot.xcps.vertx.impl.device.server.mqtts.example.handler;

import cn.geekcity.xiot.spec.codec.vertx.image.DeviceImageCodec;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.utils.future.FutureMerger;
import cn.geekcity.xiot.utils.resources.FileInResources;
import cn.geekcity.xiot.xcp.vertx.common.device.server.XcpDeviceFactory;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class XcpDeviceFactoryImpl implements XcpDeviceFactory {

    private static final Logger logger = LoggerFactory.getLogger(XcpDeviceFactoryImpl.class);
    private final Vertx vertx;

    public XcpDeviceFactoryImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public Future<DeviceImage> newInstance(String did, Summary summary) {
        return getInstance(did, summary);
    }

    @Override
    public Future<List<DeviceImage>> newInstances(List<Device> children) {
        if (!children.isEmpty()) {
            return FutureMerger.merge(children.stream()
                    .map(x -> newInstance(x.did(), x.summary()))
                    .collect(Collectors.toList()));
        } else {
            return Future.succeededFuture(new ArrayList<>());
        }
    }

    private Future<DeviceImage> getInstance(String did, Summary summary) {
        String file = "/" + summary.type().toString().replace(":", "_") + ".json";
        logger.info("getInstance: {}", file);
        return FileInResources.getInstance().getJsonObject(vertx, file)
                .map(x -> DeviceImageCodec.decode(x).did(did).summary(summary));
    }
}
