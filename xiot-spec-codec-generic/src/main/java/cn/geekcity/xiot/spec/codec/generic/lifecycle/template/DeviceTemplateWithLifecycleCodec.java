package cn.geekcity.xiot.spec.codec.generic.lifecycle.template;

import cn.geekcity.xiot.spec.codec.generic.template.DeviceTemplateCodec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import cn.geekcity.xiot.spec.template.DeviceTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceTemplateWithLifecycleCodec {

    private DeviceTemplateWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<DeviceTemplate> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", DeviceTemplateCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<DeviceTemplate>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<DeviceTemplate> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<DeviceTemplate> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, DeviceTemplateCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<DeviceTemplate>> decode(JSONArray array) {
        List<ObjectWithLifecycle<DeviceTemplate>> list = new ArrayList<>();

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
