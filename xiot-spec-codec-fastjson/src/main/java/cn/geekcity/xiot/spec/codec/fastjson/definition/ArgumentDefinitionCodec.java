package cn.geekcity.xiot.spec.codec.fastjson.definition;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.definition.ArgumentDefinition;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;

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

                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                list.add(ArgumentDefinitionCodec.decode(item));
            }
        }

        return list;
    }

    public static ArgumentDefinition decode(String type) {
        return new ArgumentDefinition(PropertyType.parse(type), 1, 1);
    }

    public static ArgumentDefinition decode(JSONObject o) {
        PropertyType type = PropertyType.parse(o.getString(Spec.PROPERTY));

        JSONArray repeat = o.getJSONArray(Spec.REPEAT);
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

    public static JSONObject encode(ArgumentDefinition def) throws JSONException {
        JSONArray repeat = new JSONArray();
        repeat.add(def.minRepeat());
        repeat.add(def.maxRepeat());

        JSONObject object = new JSONObject();
        object.put(Spec.PROPERTY, def.type().toString());
        object.put(Spec.REPEAT, repeat);
        return object;
    }

    public static JSONArray encodeArray(List<ArgumentDefinition> list) {
        JSONArray array = new JSONArray();

        for (ArgumentDefinition def : list) {
            array.add(ArgumentDefinitionCodec.encode(def));
        }

        return array;
    }
}