package cn.geekcity.xiot.spec.codec.fastjson.definition.type;

import com.alibaba.fastjson.JSONArray;
import cn.geekcity.xiot.spec.definition.urn.ActionType;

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
            array.add(type.toString());
        }

        return array;
    }
}