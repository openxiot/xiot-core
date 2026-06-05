package cn.geekcity.xiot.spec.codec.fastjson.lifecycle.c2c;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.c2c.CloudConfig;
import cn.geekcity.xiot.spec.codec.fastjson.c2c.CloudConfigCodec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CloudConfigWithLifecycleCodec {

    private CloudConfigWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<CloudConfig> object) {
        JSONObject obj = new JSONObject();
        obj.put("lifecycle", object.lifecycle().toString());
        obj.put("cloud", CloudConfigCodec.encode(object.value()));
        return obj;
    }

    public static JSONArray encode(List<ObjectWithLifecycle<CloudConfig>> list) {
        List<Object> array = new ArrayList<>();

        if (list == null) {
            return new JSONArray();
        }

        for (ObjectWithLifecycle<CloudConfig> dto : list) {
            array.add(encode(dto));
        }

        return new JSONArray(array);
    }

    public static ObjectWithLifecycle<CloudConfig> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle"));
        JSONObject obj = o.getJSONObject("cloud");
        Objects.requireNonNull(obj);
        return new ObjectWithLifecycle<>(lifecycle, CloudConfigCodec.decode(obj));
    }

    public static List<ObjectWithLifecycle<CloudConfig>> decode(JSONArray array) {
        List<ObjectWithLifecycle<CloudConfig>> list = new ArrayList<>();

        if (array == null) {
            return list;
        }

        for (Object o : array) {
            if (o instanceof JSONObject) {
                list.add(decode((JSONObject) o));
            }
        }

        return list;
    }
}
