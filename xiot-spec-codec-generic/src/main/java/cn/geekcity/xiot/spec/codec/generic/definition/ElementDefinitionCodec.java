package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ElementDefinition;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class ElementDefinitionCodec {

    private ElementDefinitionCodec() {
    }

    public static List<ElementDefinition> decode(JSONArray array) {
        List<ElementDefinition> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof String) {
                    list.add(ElementDefinitionCodec.decode((String) o));
                    continue;
                }

                if (o instanceof JSONObject) {
                    list.add(ElementDefinitionCodec.decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static ElementDefinition decode(String type) {
        return new ElementDefinition(PropertyType.parse(type), 1, 1);
    }

    public static ElementDefinition decode(JSONObject o) {
        PropertyType type = PropertyType.parse(o.getString(Spec.TYPE));

        JSONArray repeat = o.optJSONArray(Spec.SIZE);
        if (repeat == null) {
            return null;
        }

        if (repeat.length() != 2) {
            return null;
        }

        int min = repeat.getInt(0);
        int max = repeat.getInt(1);

        return new ElementDefinition(type, min, max);
    }

    public static JSONObject encode(ElementDefinition def) {
        JSONArray size = new JSONArray();
        size.put(def.minSize());
        size.put(def.maxSize());

        JSONObject object = new JSONObject();
        object.put(Spec.TYPE, def.type().toString());
        object.put(Spec.SIZE, size);
        return object;
    }

    public static JSONArray encode(List<ElementDefinition> list) {
        JSONArray array = new JSONArray();

        for (ElementDefinition def : list) {
            array.put(ElementDefinitionCodec.encode(def));
        }

        return array;
    }
}