package cn.geekcity.xiot.spec.codec.fastjson.lifecycle.type;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;

import java.util.ArrayList;
import java.util.List;

public final class DeviceTypeWithLifecycleCodec {

    private DeviceTypeWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<DeviceType> object) {
        return new JSONObject()
                .fluentPut("lifecycle", object.lifecycle().toString())
                .fluentPut("type", object.value().toString());
    }

    public static JSONArray encode(List<ObjectWithLifecycle<DeviceType>> list) {
        JSONArray array = new JSONArray();

        if (list != null) {
            for (ObjectWithLifecycle<DeviceType> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<DeviceType> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(FastJsonUtil.getStringWithDefault(o, "lifecycle", ""));
        String type = o.getString("type");
        return new ObjectWithLifecycle<>(lifecycle, new DeviceType(type));
    }

    public static List<ObjectWithLifecycle<DeviceType>> decode(JSONArray array) {
        List<ObjectWithLifecycle<DeviceType>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                list.add(decode(item));
            }
        }

        return list;
    }
}
