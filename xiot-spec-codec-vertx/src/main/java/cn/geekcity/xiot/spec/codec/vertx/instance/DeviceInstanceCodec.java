package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Service;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class DeviceInstanceCodec {

    private DeviceInstanceCodec() {
    }

    public static DeviceInstance decode(JsonObject object) {
        Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), object.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.getValue(Spec.DESCRIPTION));
        List<Service> services = ServiceCodec.decode(object.getJsonArray(Spec.SERVICES));
        return new DeviceInstance(type, description, services);
    }


    public static JsonObject encode(DeviceInstance device) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, device.type().toString());

        if (!device.description().isEmpty()) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(device.description()));
        }

        o.put(Spec.SERVICES, new JsonArray(device.services().values().stream().sorted().map(ServiceCodec::encode).collect(Collectors.toList())));
        return o;
    }
}