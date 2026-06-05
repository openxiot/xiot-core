package cn.geekcity.xiot.spec.codec.vertx.lifecycle.c2c;

import cn.geekcity.xiot.spec.c2c.CloudConfig;
import cn.geekcity.xiot.spec.codec.vertx.c2c.CloudConfigCodec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class CloudConfigWithLifecycleCodec {

    private CloudConfigWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<CloudConfig> object) {
        JsonObject obj = new JsonObject();
        obj.put("lifecycle", object.lifecycle().toString());
        obj.put("cloud", CloudConfigCodec.encode(object.value()));
        return obj;
    }

    public static JsonArray encode(List<ObjectWithLifecycle<CloudConfig>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<CloudConfig> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<CloudConfig> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle"));
        JsonObject obj = o.getJsonObject("cloud");
        return new ObjectWithLifecycle<>(lifecycle, CloudConfigCodec.decode(obj));
    }

    public static List<ObjectWithLifecycle<CloudConfig>> decode(JsonArray array) {
        List<ObjectWithLifecycle<CloudConfig>> list = new ArrayList<>();

        if (array == null) {
            return list;
        }
        for (Object o : array) {
            if (o instanceof JsonObject) {
                list.add(decode((JsonObject)o));
            }
        }

        return list;
    }
}
