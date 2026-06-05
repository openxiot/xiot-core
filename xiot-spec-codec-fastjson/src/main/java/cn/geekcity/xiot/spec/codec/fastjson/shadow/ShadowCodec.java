package cn.geekcity.xiot.spec.codec.fastjson.shadow;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.shadow.Shadow;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ShadowCodec {

    private ShadowCodec() {
    }

    public static List<Shadow> decode(JSONArray array) {
        List<Shadow> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                JSONObject o = array.getJSONObject(i);
                list.add(decode(o));
            }
        }

        return list;
    }

    public static Shadow decode(JSONObject o) {
        int siid = FastJsonUtil.getIntWithDefault(o, "siid", 0);
        int piid = FastJsonUtil.getIntWithDefault(o, "piid", 0);
        Object value = o.get("value");
        if (value instanceof JSONObject) {
            Object valueItem = ((JSONObject) value).get("value");
            if (valueItem != null) {
                value = valueItem;
            }
        }
        int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
        String description = FastJsonUtil.getStringWithDefault(o, "description", "");

        return new Shadow(siid, piid, value).status(status).description(description);
    }

    public static JSONArray encode(Collection<Shadow> shortcuts) {
        JSONArray list = new JSONArray();

        for (Shadow m : shortcuts) {
            list.add(encode(m));
        }

        return new JSONArray(list);
    }

    public static JSONObject encode(Shadow m) {
        JSONObject o = new JSONObject()
                .fluentPut("siid", m.siid())
                .fluentPut("piid", m.piid())
                .fluentPut("status", m.status());

        if (m.status() >= 0) {
            o.put("value", m.value());
        } else {
            o.put("description", m.description());
        }

        return o;
    }
}
