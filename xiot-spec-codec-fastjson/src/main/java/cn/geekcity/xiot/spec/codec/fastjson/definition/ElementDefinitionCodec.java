package cn.geekcity.xiot.spec.codec.fastjson.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ElementDefinition;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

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

        JSONArray repeat = o.getJSONArray(Spec.SIZE);
        if (repeat == null) {
            return null;
        }

        if (repeat.size() != 2) {
            return null;
        }

        int min = repeat.getIntValue(0);
        int max = repeat.getIntValue(1);

        return new ElementDefinition(type, min, max);
    }

    public static JSONObject encode(ElementDefinition def) {
        JSONArray size = new JSONArray();
        size.add(def.minSize());
        size.add(def.maxSize());

        JSONObject object = new JSONObject();
        object.put(Spec.TYPE, def.type().toString());
        object.put(Spec.SIZE, size);
        return object;
    }

    public static JSONArray encode(List<ElementDefinition> list) {
        JSONArray array = new JSONArray();

        for (ElementDefinition def : list) {
            array.add(ElementDefinitionCodec.encode(def));
        }

        return array;
    }
}