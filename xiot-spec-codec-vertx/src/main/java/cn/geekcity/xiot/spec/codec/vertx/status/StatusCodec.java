package cn.geekcity.xiot.spec.codec.vertx.status;

import cn.geekcity.xiot.spec.status.AbstractStatus;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class StatusCodec {

    private StatusCodec() {
    }

    public static AbstractStatus decode(JsonObject o) {
        int status = o.getInteger("status", 0);
        String description = o.getString("description", "description");
        return new AbstractStatus(status, description);
    }

    public static JsonObject encode(AbstractStatus status) {
        JsonObject o = new JsonObject();
        o.put("status", status.status());
        o.put("description", status.description());
        return o;
    }
}
