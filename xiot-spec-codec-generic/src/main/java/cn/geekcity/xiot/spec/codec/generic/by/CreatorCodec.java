package cn.geekcity.xiot.spec.codec.generic.by;

import cn.geekcity.xiot.spec.by.Creator;
import org.json.JSONObject;

public class CreatorCodec {

    private CreatorCodec() {
    }

    public static JSONObject encode(Creator x) {
        return new JSONObject()
                .put("id", x.id())
                .put("name", x.name())
                .put("timestamp", x.timestamp());
    }

    public static Creator decode(JSONObject o) {
        if (o == null) {
            return null;
        }

        return new Creator()
                .id(o.getString("id"))
                .name(o.getString("name"))
                .timestamp(o.getLong("timestamp"));
    }
}
