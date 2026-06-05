package cn.geekcity.xiot.spec.codec.vertx.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class ArgumentDefinitionCodec {

    private ArgumentDefinitionCodec() {
    }

    public static List<ArgumentDefinition> decode(JsonArray array) {
        List<ArgumentDefinition> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof String) {
                    list.add(ArgumentDefinitionCodec.decode((String) o));
                    continue;
                }

                if (o instanceof JsonObject) {
                    list.add(ArgumentDefinitionCodec.decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static ArgumentDefinition decode(String type) {
        return new ArgumentDefinition(PropertyType.parse(type), 1, 1);
    }

    public static ArgumentDefinition decode(JsonObject o) {
        PropertyType type = PropertyType.parse(o.getString(Spec.PROPERTY, ""));

        JsonArray repeat = o.getJsonArray(Spec.REPEAT, null);
        if (repeat == null) {
            return null;
        }

        if (repeat.size() != 2) {
            return null;
        }

        int min = repeat.getInteger(0);
        int max = repeat.getInteger(1);

        return new ArgumentDefinition(type, min, max);
    }

    public static JsonObject encode(ArgumentDefinition def) {
        JsonArray repeat = new JsonArray();
        repeat.add(def.minRepeat());
        repeat.add(def.maxRepeat());

        JsonObject object = new JsonObject();
        object.put(Spec.PROPERTY, def.type().toString());
        object.put(Spec.REPEAT, repeat);
        return object;
    }

    public static JsonArray encode(List<ArgumentDefinition> list) {
        JsonArray array = new JsonArray();

        for (ArgumentDefinition def : list) {
            array.add(ArgumentDefinitionCodec.encode(def));
        }

        return array;
    }
}