package cn.geekcity.xiot.spec.codec.generic.instance;

import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.instance.Argument;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public final class ArgumentCodec {

    private ArgumentCodec() {
    }

    public static List<Argument> decode(JSONArray array) {
        List<Argument> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                Object o = array.get(i);

                if (o instanceof Integer) {
                    list.add(ArgumentCodec.decode((Integer) o));
                    continue;
                }

                if (o instanceof JSONObject) {
                    list.add(ArgumentCodec.decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static Argument decode(int piid) {
        return new Argument(piid, 1, 1);
    }

    public static Argument decode(JSONObject o) {
        int piid = o.getInt(Spec.PIID);
        int min = 0;
        int max = 0;

        JSONArray repeat = o.optJSONArray(Spec.REPEAT);
        if (repeat != null) {
            if (repeat.length() == 2) {
                min = repeat.getInt(0);
                max = repeat.getInt(1);
            }
        }

        return new Argument(piid, min, max);
    }

    public static JSONObject encode(Argument def) throws JSONException {
        JSONObject object = new JSONObject();
        object.put(Spec.PIID, def.piid());

        if (def.maxRepeat() > 0) {
            JSONArray repeat = new JSONArray();
            repeat.put(def.minRepeat());
            repeat.put(def.maxRepeat());
            object.put(Spec.REPEAT, repeat);
        }

        return object;
    }

    public static JSONArray encode(Collection<Argument> list) {
        JSONArray array = new JSONArray();

        for (Argument def : list) {
            array.put(ArgumentCodec.encode(def));
        }

        return array;
    }
}