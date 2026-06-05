package cn.geekcity.xiot.spec.codec.generic.lifecycle.app;

import cn.geekcity.xiot.spec.app.Application;
import cn.geekcity.xiot.spec.codec.generic.app.ApplicationCodec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class AppConfigWithLifecycleCodec {

    private AppConfigWithLifecycleCodec() {
    }

    public static JSONObject encode(ObjectWithLifecycle<Application> object) {
        return new JSONObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("application", ApplicationCodec.encode(object.value()));
    }

    public static JSONArray encode(List<ObjectWithLifecycle<Application>> list) {
        JSONArray array = new JSONArray();

        if (list != null) {
            for (ObjectWithLifecycle<Application> dto : list) {
                array.put(encode(dto));
            }
        }

        return array;
    }

    public static ObjectWithLifecycle<Application> decode(JSONObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle"));
        JSONObject application = o.getJSONObject("application");
        return new ObjectWithLifecycle<>(lifecycle, ApplicationCodec.decode(application));
    }

    public static List<ObjectWithLifecycle<Application>> decode(JSONArray array) {
        List<ObjectWithLifecycle<Application>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }
}
