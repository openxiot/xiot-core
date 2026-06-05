package cn.geekcity.xiot.spec.codec.generic.lifecycle.type;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceTypeWithLifecycleCodec {

    private DeviceTypeWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<DeviceType> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("type", object.value().toString());
    }

    public static JSONArray encode(List<ObjectWithLifecycle<DeviceType>> list) {
        List<JSONObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<DeviceType> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<DeviceType> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.optString("lifecycle", ""));
        String type = o.getString("type");
        return new ObjectWithLifecycle<>(lifecycle, new DeviceType(type));
    }

    public static List<ObjectWithLifecycle<DeviceType>> decode(JSONArray array) {
        List<ObjectWithLifecycle<DeviceType>> list = new ArrayList<>();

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
