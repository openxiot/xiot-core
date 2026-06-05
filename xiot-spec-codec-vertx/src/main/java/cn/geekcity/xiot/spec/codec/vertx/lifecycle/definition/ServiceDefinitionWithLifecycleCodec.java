package cn.geekcity.xiot.spec.codec.vertx.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.vertx.definition.ServiceDefinitionCodec;
import cn.geekcity.xiot.spec.definition.ServiceDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class ServiceDefinitionWithLifecycleCodec {

    private ServiceDefinitionWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<ServiceDefinition> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", ServiceDefinitionCodec.encode(object.value()));
    }

    public static JsonArray encode(List<ObjectWithLifecycle<ServiceDefinition>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<ServiceDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<ServiceDefinition> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        JsonObject definition = o.getJsonObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, ServiceDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<ServiceDefinition>> decode(JsonArray array) {
        List<ObjectWithLifecycle<ServiceDefinition>> list = new ArrayList<>();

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
