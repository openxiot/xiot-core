package cn.geekcity.xiot.support.codegen.vertx.codec.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.DeviceController;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controller.ServiceController;
import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import io.vertx.core.json.JsonObject;

public class DeviceControllerCodec {

    private DeviceControllerCodec() {
    }

    public static DeviceController<?> decode(JsonObject object) {
        Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<ServiceController> services = ServiceControllerCodec.decode(object.getJsonArray(Spec.SERVICES));
        return new DeviceController<>(type, description, services);
    }
}
