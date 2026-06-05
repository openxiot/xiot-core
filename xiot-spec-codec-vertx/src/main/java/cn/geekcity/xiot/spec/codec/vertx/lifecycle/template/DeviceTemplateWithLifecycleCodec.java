package cn.geekcity.xiot.spec.codec.vertx.lifecycle.template;

import cn.geekcity.xiot.spec.codec.vertx.template.DeviceTemplateCodec;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import cn.geekcity.xiot.spec.template.DeviceTemplate;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceTemplateWithLifecycleCodec {

    private DeviceTemplateWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<DeviceTemplate> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", DeviceTemplateCodec.encode(object.value()));
    }

    public static JsonArray encode(List<ObjectWithLifecycle<DeviceTemplate>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<DeviceTemplate> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<DeviceTemplate> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        JsonObject definition = o.getJsonObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, DeviceTemplateCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<DeviceTemplate>> decode(JsonArray array) {
        List<ObjectWithLifecycle<DeviceTemplate>> list = new ArrayList<>();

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
