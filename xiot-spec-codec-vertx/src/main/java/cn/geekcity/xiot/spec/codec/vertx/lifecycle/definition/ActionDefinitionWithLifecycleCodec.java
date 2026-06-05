package cn.geekcity.xiot.spec.codec.vertx.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.vertx.definition.ActionDefinitionCodec;
import cn.geekcity.xiot.spec.definition.ActionDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class ActionDefinitionWithLifecycleCodec {

    private ActionDefinitionWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<ActionDefinition> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", ActionDefinitionCodec.encode(object.value()));
    }

    public static JsonArray encode(List<ObjectWithLifecycle<ActionDefinition>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<ActionDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<ActionDefinition> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        JsonObject definition = o.getJsonObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, ActionDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<ActionDefinition>> decode(JsonArray array) {
        List<ObjectWithLifecycle<ActionDefinition>> list = new ArrayList<>();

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
