package cn.geekcity.xiot.spec.codec.generic.somewhere;

import cn.geekcity.xiot.spec.where.Somewhere;
import cn.geekcity.xiot.spec.where.Where;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public class SomewhereCodec {

    private SomewhereCodec() {
    }

    public static List<Somewhere> decode(List<JSONObject> list) {
        List<Somewhere> devices = new ArrayList<>();

        if (list != null) {
            for (JSONObject object : list) {
                devices.add(SomewhereCodec.decode(object));
            }
        }

        return devices;
    }

    public static Somewhere decode(JSONObject object) {
        if (object == null) {
            return null;
        }

        String where = object.optString("where", null);
        String spaceId = object.optString("spaceId", null);
        int index = object.optInt("index", -1);

        return new Somewhere(Where.of(where), spaceId, index);
    }

    public static List<Somewhere> decode(JSONArray array) {
        List<Somewhere> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                list.add(decode(array.getJSONObject(i)));
            }
        }

        return list;
    }

    public static JSONObject encode(Somewhere s) {
        JSONObject o = new JSONObject();

        if (s.where() != null) {
            o.put("where", s.where().toString());
        }

        if (s.spaceId() != null) {
            o.put("spaceId", s.spaceId());
        }

        if (s.index() >= 0) {
            o.put("index", s.index());
        }

        return o;
    }
    public static JSONArray encode(List<Somewhere> list) {
        JSONArray array = new JSONArray();

        for (Somewhere s : list) {
            array.put(encode(s));
        }

        return array;
    }
}