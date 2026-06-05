package cn.geekcity.xiot.spec.codec.generic.lifecycle.instance;

import cn.geekcity.xiot.spec.codec.generic.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceWithLifecycleCodec {

    private DeviceWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<DeviceInstance> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", DeviceInstanceCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<DeviceInstance>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<DeviceInstance> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<DeviceInstance> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, DeviceInstanceCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<DeviceInstance>> decode(JSONArray array) {
        List<ObjectWithLifecycle<DeviceInstance>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject)o));
                }
            }
        }

        return list;
    }
}
