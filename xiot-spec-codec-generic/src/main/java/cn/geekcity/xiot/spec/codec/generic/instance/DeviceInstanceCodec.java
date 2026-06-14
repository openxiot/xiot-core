package cn.geekcity.xiot.spec.codec.generic.instance;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Service;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class DeviceInstanceCodec {

    private DeviceInstanceCodec() {
    }

    public static DeviceInstance decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString(Spec.LIFECYCLE, ""));

        Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), o.optString(Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(o.get(Spec.DESCRIPTION));
        List<Service> services = ServiceCodec.decode(o.optJSONArray(Spec.SERVICES));

        DeviceInstance instance = new DeviceInstance(type, description, services);
        instance.lifecycle(lifecycle);
        return instance;
    }

    public static JSONObject encode(DeviceInstance device) {
        JSONObject o = new JSONObject();

        if (device.lifecycle() != Lifecycle.UNDEFINED) {
            o.put(Spec.LIFECYCLE, device.lifecycle().toString());
        }

        o.put(Spec.TYPE, device.type().toString());

        if (!device.description().isEmpty()) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(device.description()));
        }

        JSONArray services = new JSONArray();

        for (Service service : device.services().values()) {
            services.put(ServiceCodec.encode(service));
        }

        o.put(Spec.SERVICES, services);

        return o;
    }
}