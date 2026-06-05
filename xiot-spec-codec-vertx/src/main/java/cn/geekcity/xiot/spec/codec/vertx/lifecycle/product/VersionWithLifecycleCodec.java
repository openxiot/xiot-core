package cn.geekcity.xiot.spec.codec.vertx.lifecycle.product;

import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class VersionWithLifecycleCodec {

    private VersionWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<Integer> o) {
        return new JsonObject()
                .put("lifecycle", o.lifecycle().toString())
                .put("version", o.value());
    }

    public static List<ObjectWithLifecycle<Integer>> decode(JsonArray array) {
        List<ObjectWithLifecycle<Integer>> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<ObjectWithLifecycle<Integer>> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (ObjectWithLifecycle<Integer> o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }

    public static ObjectWithLifecycle<Integer> decode(JsonObject o) {
        return new ObjectWithLifecycle<>(
                Lifecycle.fromString(o.getString("lifecycle")),
                o.getInteger("version")
        );
    }
}
