package cn.geekcity.xiot.support.codegen.vertx.codec.controlled;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.DeviceControlled;
import cn.geekcity.xiot.support.codegen.vertx.typedef.controlled.ServiceControlled;
import io.vertx.core.json.JsonObject;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class DeviceControlledCodec {

    private DeviceControlledCodec() {
    }

    public static DeviceControlled decode(JsonObject object) {
        Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<ServiceControlled> services = ServiceControlledCodec.decode(object.getJsonArray(Spec.SERVICES));
        return new DeviceControlled(type, description, services);
    }
}
