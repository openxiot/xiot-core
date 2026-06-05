package cn.geekcity.xiot.spec.codec.vertx.lifecycle.definition;

import cn.geekcity.xiot.spec.codec.vertx.definition.FormatDefinitionCodec;
import cn.geekcity.xiot.spec.definition.FormatDefinition;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class FormatDefinitionWithLifecycleCodec {

    private FormatDefinitionWithLifecycleCodec() {
    }

    public static JsonObject encode(ObjectWithLifecycle<FormatDefinition> object) {
        return new JsonObject()
                .put("lifecycle", object.lifecycle().toString())
                .put("definition", FormatDefinitionCodec.encode(object.value()));
    }

    public static JsonArray encode(List<ObjectWithLifecycle<FormatDefinition>> list) {
        List<JsonObject> array = new ArrayList<>();

        if (list != null) {
            for (ObjectWithLifecycle<FormatDefinition> dto : list) {
                array.add(encode(dto));
            }
        }

        return new JsonArray(array);
    }

    public static ObjectWithLifecycle<FormatDefinition> decode(JsonObject o) {
        Lifecycle lifecycle = Lifecycle.fromString(o.getString("lifecycle", ""));
        JsonObject definition = o.getJsonObject("definition");
        return new ObjectWithLifecycle<>(lifecycle, FormatDefinitionCodec.decode(definition));
    }

    public static List<ObjectWithLifecycle<FormatDefinition>> decode(JsonArray array) {
        List<ObjectWithLifecycle<FormatDefinition>> list = new ArrayList<>();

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
