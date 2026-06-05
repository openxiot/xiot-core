package cn.geekcity.xiot.spec.codec.fastjson.definition.type;

import com.alibaba.fastjson.JSONArray;
import cn.geekcity.xiot.spec.definition.urn.EventType;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class EventTypeCodec {

    private EventTypeCodec() {

    }

    public static List<EventType> decode(JSONArray array) {
        List<EventType> types = new ArrayList<>();

        if (array == null) {
            return types;
        }

        for (Object o : array) {
            if (o instanceof String) {
                types.add(EventType.parse((String)o));
            }
        }

        return types;
    }

    public static JSONArray encode(List<EventType> list) {
        JSONArray array = new JSONArray();

        for (EventType type : list) {
            array.add(type.toString());
        }

        return array;
    }
}