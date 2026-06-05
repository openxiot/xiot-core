package cn.geekcity.xiot.spec.codec.generic.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.generic.definition.DeviceDefinitionCodec;
import cn.geekcity.xiot.spec.definition.DeviceDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceDefinitionWithLifecycleCodec {

    private DeviceDefinitionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<DeviceDefinition> object) {
            return new JSONObject()
                    .put("lifecycle", object.lifecycle().toString())
                    .put("definition", DeviceDefinitionCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<DeviceDefinition>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<DeviceDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<DeviceDefinition> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        JSONObject definition = o.getJSONObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, DeviceDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<DeviceDefinition>> decode(JSONArray array) {
        List<ObjectWithLifecycle<DeviceDefinition>> list = new ArrayList<>();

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
