package cn.geekcity.xiot.spec.codec.fastjson.instance;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.instance.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class DeviceInstanceCodec {

    private DeviceInstanceCodec() {
    }

    public static DeviceInstance decode(JSONObject object) {
        Urn type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), FastJsonUtil.getStringWithDefault(object, Spec.TYPE, ""));
        Map<String, String> description = DescriptionCodec.decode(object.get(Spec.DESCRIPTION));
        List<Service> services = ServiceCodec.decode(object.getJSONArray(Spec.SERVICES));
        return new DeviceInstance(type, description, services);
    }

    public static JSONObject encode(DeviceInstance device) {
        JSONObject o = new JSONObject();
        o.put(Spec.TYPE, device.type().toString());

        if (device.description().size() > 0) {
            o.put(Spec.DESCRIPTION, DescriptionCodec.encode(device.description()));
        }

        JSONArray services = new JSONArray();

        for (Service service : device.services().values()) {
            services.add(ServiceCodec.encode(service));
        }

        o.put(Spec.SERVICES, services);

        return o;
    }
}