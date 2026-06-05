package cn.geekcity.xiot.spec.codec.vertx.lifecycle.type;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceTypeWithLifecycleCodec {

    private DeviceTypeWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<DeviceType> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("type", object.value().toString());
    }

    public static JsonArray encode(List<ObjectWithLifecycle<DeviceType>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<DeviceType> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<DeviceType> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        String type = o.getString("type");
        return new ObjectWithLifecycle<>(lifecycle, new DeviceType(type));
    }

    public static List<ObjectWithLifecycle<DeviceType>> decode(JsonArray array) {
        List<ObjectWithLifecycle<DeviceType>> list = new ArrayList<>();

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
