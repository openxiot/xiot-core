package cn.geekcity.xiot.spec.codec.vertx.lifecycle.instance;

import cn.geekcity.xiot.spec.codec.vertx.instance.DeviceInstanceCodec;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceInstanceWithLifecycleCodec {

    private DeviceInstanceWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<DeviceInstance> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", DeviceInstanceCodec.encode(object.value()));
    }

    public static JsonArray encode(List<ObjectWithLifecycle<DeviceInstance>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<DeviceInstance> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<DeviceInstance> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        JsonObject definition = o.getJsonObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, DeviceInstanceCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<DeviceInstance>> decode(JsonArray array) {
        List<ObjectWithLifecycle<DeviceInstance>> list = new ArrayList<>();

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
