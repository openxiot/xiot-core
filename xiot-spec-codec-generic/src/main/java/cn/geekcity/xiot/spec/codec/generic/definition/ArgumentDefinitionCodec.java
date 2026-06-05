package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class ArgumentDefinitionCodec {

    private ArgumentDefinitionCodec() {
    }

    public static List<ArgumentDefinition> decodeArray(JSONArray array) {
        List<ArgumentDefinition> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof String) {
                    list.add(ArgumentDefinitionCodec.decode((String) o));
                    continue;
                }

                if (o instanceof JSONObject) {
                    list.add(ArgumentDefinitionCodec.decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static ArgumentDefinition decode(String type) {
        return new ArgumentDefinition(PropertyType.parse(type), 1, 1);
    }

    public static ArgumentDefinition decode(JSONObject o) {
        PropertyType type = PropertyType.parse(o.getString(Spec.PROPERTY));

        JSONArray repeat = o.optJSONArray(Spec.REPEAT);
        if (repeat == null) {
            return null;
        }

        if (repeat.length() != 2) {
            return null;
        }

        int min = repeat.getInt(0);
        int max = repeat.getInt(1);

        return new ArgumentDefinition(type, min, max);
    }

    public static JSONObject encode(ArgumentDefinition def) throws JSONException {
        JSONArray repeat = new JSONArray();
        repeat.put(def.minRepeat());
        repeat.put(def.maxRepeat());

        JSONObject object = new JSONObject();
        object.put(Spec.PROPERTY, def.type().toString());
        object.put(Spec.REPEAT, repeat);
        return object;
    }

    public static JSONArray encodeArray(List<ArgumentDefinition> list) {
        JSONArray array = new JSONArray();

        for (ArgumentDefinition def : list) {
            array.put(ArgumentDefinitionCodec.encode(def));
        }

        return array;
    }
}