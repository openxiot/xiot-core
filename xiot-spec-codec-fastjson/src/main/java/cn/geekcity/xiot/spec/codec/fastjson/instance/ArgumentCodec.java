package cn.geekcity.xiot.spec.codec.fastjson.instance;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.instance.Argument;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class ArgumentCodec {

    private ArgumentCodec() {
    }

    public static List<Argument> decode(JSONArray array) {
        List<Argument> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof Integer) {
                    list.add(ArgumentCodec.decode((Integer) o));
                    continue;
                }

                if (o instanceof JSONObject) {
                    list.add(ArgumentCodec.decode((JSONObject) o));
                }

                if (o instanceof Map) {
                    list.add(ArgumentCodec.decode((JSONObject) JSONObject.toJSON(o)));
                }
            }
        }

        return list;
    }

    public static Argument decode(int piid) {
        return new Argument(piid, 1, 1);
    }

    public static Argument decode(JSONObject o) {
        int piid = o.getInteger(Spec.PIID);
        int min = 0;
        int max = 0;

        JSONArray repeat = o.getJSONArray(Spec.REPEAT);
        if (repeat != null) {
            if (repeat.size() == 2) {
                min = repeat.getIntValue(0);
                max = repeat.getIntValue(1);
            }
        }

        return new Argument(piid, min, max);
    }

    public static JSONObject encode(Argument def) throws JSONException {
        JSONObject object = new JSONObject();
        object.put(Spec.PIID, def.piid());

        if (def.maxRepeat() > 0) {
            JSONArray repeat = new JSONArray();
            repeat.add(def.minRepeat());
            repeat.add(def.maxRepeat());
            object.put(Spec.REPEAT, repeat);
        }

        return object;
    }

    public static JSONArray encode(Collection<Argument> list) {
        JSONArray array = new JSONArray();

        for (Argument def : list) {
            array.add(ArgumentCodec.encode(def));
        }

        return array;
    }
}