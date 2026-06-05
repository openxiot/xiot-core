package cn.geekcity.xiot.spec.codec.generic.shadow;

import cn.geekcity.xiot.spec.shadow.Shadow;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ShadowCodec {

    private ShadowCodec() {
    }

    public static List<Shadow> decode(JSONArray array) {
        List<Shadow> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                JSONObject o = array.getJSONObject(i);
                list.add(decode(o));
            }
        }

        return list;
    }

    public static Shadow decode(JSONObject o) {
        int siid = o.optInt("siid", 0);
        int piid = o.optInt("piid", 0);
        Object value = o.opt("value");
        if (value instanceof JSONObject) {
            Object valueItem = ((JSONObject) value).opt("value");
            if (valueItem != null) {
                value = valueItem;
            }
        }
        int status = o.optInt("status", 0);
        String description = o.optString("description", "");

        return new Shadow(siid, piid, value).status(status).description(description);
    }

    public static JSONArray encode(Collection<Shadow> shortcuts) {
        List<JSONObject> list = new ArrayList<>();

        for (Shadow m : shortcuts) {
            list.add(encode(m));
        }

        return new JSONArray(list);
    }

    public static JSONObject encode(Shadow m) {
        JSONObject o = new JSONObject()
                .put("siid", m.siid())
                .put("piid", m.piid())
                .put("status", m.status());

        if (m.status() >= 0) {
            o.put("value", m.value());
        } else {
            o.put("description", m.description());
        }

        return o;
    }
}
