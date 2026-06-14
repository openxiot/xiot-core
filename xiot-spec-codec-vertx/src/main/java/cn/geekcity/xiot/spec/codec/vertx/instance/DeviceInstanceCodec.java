package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class DeviceInstanceCodec {

    private DeviceInstanceCodec() {
    }

    public static DeviceInstance decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString(Spec.LIFECYCLE, ""));
        Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), o.getString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.getValue(Spec.DESCRIPTION));
        List<Service> services = ServiceCodec.decode(o.getJsonArray(Spec.SERVICES));

        DeviceInstance instance = new DeviceInstance(type, description, services);
        instance.lifecycle(lifecycle);

        return instance;
    }


    public static JsonObject encode(DeviceInstance device) {
        JsonObject o = new JsonObject();
        o.put(Spec.TYPE, device.type().toString());

        if (!device.description().isEmpty()) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(device.description()));
        }

        o.put(Spec.SERVICES, new JsonArray(device.services().values().stream().sorted().map(ServiceCodec::encode).collect(Collectors.toList())));

        if (device.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, device.lifecycle().toString());
        }

        return o;
    }
}