package cn.geekcity.xiot.spec.codec.vertx.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.vertx.definition.UnitDefinitionCodec;
import cn.geekcity.xiot.spec.definition.UnitDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class UnitDefinitionWithLifecycleCodec {

    private UnitDefinitionWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<UnitDefinition> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", UnitDefinitionCodec.encode(object.value()));
    }

    public static JsonArray encode(List<ObjectWithLifecycle<UnitDefinition>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<UnitDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<UnitDefinition> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        JsonObject definition = o.getJsonObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, UnitDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<UnitDefinition>> decode(JsonArray array) {
        List<ObjectWithLifecycle<UnitDefinition>> list = new ArrayList<>();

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
