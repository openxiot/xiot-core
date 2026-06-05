package cn.geekcity.xiot.spec.codec.generic.definition.type;

import cn.geekcity.xiot.spec.definition.urn.ActionType;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class ActionTypeCodec {

    private ActionTypeCodec() {

    }

    public static List<ActionType> decode(JSONArray array) {
        List<ActionType> types = new ArrayList<>();

        if (array == null) {
            return types;
        }

        for (Object o : array) {
            if (o instanceof String) {
                types.add(ActionType.parse((String)o));
            }
        }

        return types;
    }

    public static JSONArray encode(List<ActionType> list) {
        JSONArray array = new JSONArray();

        for (ActionType type : list) {
            array.put(type.toString());
        }

        return array;
    }
}