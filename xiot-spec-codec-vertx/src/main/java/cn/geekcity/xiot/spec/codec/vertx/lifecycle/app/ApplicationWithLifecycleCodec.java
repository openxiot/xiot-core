package cn.geekcity.xiot.spec.codec.vertx.lifecycle.app;

import cn.geekcity.xiot.spec.app.Application;
import cn.geekcity.xiot.spec.codec.vertx.app.ApplicationCodec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class ApplicationWithLifecycleCodec {

    private ApplicationWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<Application> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("application", ApplicationCodec.encode(object.value()));
    }

    public static JsonArray encode(List<ObjectWithLifecycle<Application>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<Application> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<Application> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        JsonObject application = o.getJsonObject("application");
        return new ObjectWithLifecycle<>(lifecycle, ApplicationCodec.decode(application));
    }

    public static List<ObjectWithLifecycle<Application>> decode(JsonArray array) {
        List<ObjectWithLifecycle<Application>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject)o));
                }
            }
        }

        return list;
    }
}
