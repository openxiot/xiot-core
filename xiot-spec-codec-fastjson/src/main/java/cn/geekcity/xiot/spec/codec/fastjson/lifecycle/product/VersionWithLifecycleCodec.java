package cn.geekcity.xiot.spec.codec.fastjson.lifecycle.product;

import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class VersionWithLifecycleCodec {

    private VersionWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<Integer> o) {
        return new JSONObject()
                .fluentPut("lifecycle", o.lifecycle().toString())
                .fluentPut("version", o.value());
    }

    public static List<ObjectWithLifecycle<Integer>> decode(JSONArray array) {
        List<ObjectWithLifecycle<Integer>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<ObjectWithLifecycle<Integer>> array) {
        List<JSONObject> list = new ArrayList<>();

        if (array != null) {
            for (ObjectWithLifecycle<Integer> o : array) {
                list.add(encode(o));
            }
        }

        return new JSONArray().fluentAddAll(list);
    }

    public static ObjectWithLifecycle<Integer> decode(JSONObject o) {
        return new ObjectWithLifecycle<>(
                Lifecycle.fromString(o.getString("lifecycle")),
                o.getInteger("version")
        );
    }
}
