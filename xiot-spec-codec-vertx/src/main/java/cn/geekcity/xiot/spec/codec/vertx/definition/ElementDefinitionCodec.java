package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ElementDefinition;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class ElementDefinitionCodec {

    private ElementDefinitionCodec() {
    }

    public static List<ElementDefinition> decode(JsonArray array) {
        List<ElementDefinition> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof String) {
                    list.add(ElementDefinitionCodec.decode((String) o));
                    continue;
                }

                if (o instanceof JsonObject) {
                    list.add(ElementDefinitionCodec.decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static ElementDefinition decode(String type) {
        return new ElementDefinition(PropertyType.parse(type), 1, 1);
    }

    public static ElementDefinition decode(JsonObject o) {
        PropertyType type = PropertyType.parse(o.getString(Spec.TYPE, ""));

        JsonArray repeat = o.getJsonArray(Spec.SIZE, null);
        if (repeat == null) {
            return null;
        }

        if (repeat.size() != 2) {
            return null;
        }

        int min = repeat.getInteger(0);
        int max = repeat.getInteger(1);

        return new ElementDefinition(type, min, max);
    }

    public static JsonObject encode(ElementDefinition def) {
        JsonArray size = new JsonArray();
        size.add(def.minSize());
        size.add(def.maxSize());

        JsonObject object = new JsonObject();
        object.put(Spec.TYPE, def.type().toString());
        object.put(Spec.SIZE, size);
        return object;
    }

    public static JsonArray encode(List<ElementDefinition> list) {
        JsonArray array = new JsonArray();

        for (ElementDefinition def : list) {
            array.add(ElementDefinitionCodec.encode(def));
        }

        return array;
    }
}