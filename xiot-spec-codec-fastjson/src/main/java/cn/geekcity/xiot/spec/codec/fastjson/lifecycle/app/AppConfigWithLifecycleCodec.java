package cn.geekcity.xiot.spec.codec.fastjson.lifecycle.app;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.app.Application;
import cn.geekcity.xiot.spec.codec.fastjson.app.ApplicationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;

import java.util.ArrayList;
import java.util.List;

public final class AppConfigWithLifecycleCodec {

    private AppConfigWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<Application> object) {
        return new JSONObject()
                .fluentPut("lifecycle", object.lifecycle().toString())
                .fluentPut("application", ApplicationCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<Application>> list) {
        JSONArray array = new JSONArray();

        if (list != null) {
            for (ObjectWithLifecycle<Application> dto : list) {
                array.add(encode(dto));
            }
        }

        return array;
    }

    public static ObjectWithLifecycle<Application> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(FastJsonUtil.getStringWithDefault(o, "lifecycle", ""));
        JSONObject application = o.getJSONObject("application");
        return new ObjectWithLifecycle<>(lifecycle, ApplicationCodec.decode(application));
    }

    public static List<ObjectWithLifecycle<Application>> decode(JSONArray array) {
        List<ObjectWithLifecycle<Application>> list = new ArrayList<>();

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
