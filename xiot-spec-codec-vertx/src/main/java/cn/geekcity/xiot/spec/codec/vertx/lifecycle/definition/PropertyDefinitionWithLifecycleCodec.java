package cn.geekcity.xiot.spec.codec.vertx.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.vertx.definition.PropertyDefinitionCodec;
import cn.geekcity.xiot.spec.definition.PropertyDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class PropertyDefinitionWithLifecycleCodec {

    private PropertyDefinitionWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<PropertyDefinition<?>> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", PropertyDefinitionCodec.encode(object.value()));
    }

    public static JsonArray encode(List<ObjectWithLifecycle<PropertyDefinition<?>>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<PropertyDefinition<?>> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<PropertyDefinition<?>> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        JsonObject definition = o.getJsonObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, PropertyDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<PropertyDefinition<?>>> decode(JsonArray array) {
        List<ObjectWithLifecycle<PropertyDefinition<?>>> list = new ArrayList<>();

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
