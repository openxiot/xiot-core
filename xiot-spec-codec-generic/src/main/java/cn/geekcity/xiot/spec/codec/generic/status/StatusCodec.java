package cn.geekcity.xiot.spec.codec.generic.status;

import cn.geekcity.xiot.spec.status.AbstractStatus;
import org.json.JSONObject;

public final class StatusCodec {

    private StatusCodec() {
    }

    public static AbstractStatus decode(JSONObject o) {
        int status = o.optInt("status", 0);
        String description = o.optString("description", "description");
        return new AbstractStatus(status, description);
    }

    public static JSONObject encode(AbstractStatus status) {
        JSONObject o = new JSONObject();
        o.put("status", status.status());
        o.put("description", status.description());
        return o;
    }
}
