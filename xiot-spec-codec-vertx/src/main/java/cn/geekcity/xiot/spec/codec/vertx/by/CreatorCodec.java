package cn.geekcity.xiot.spec.codec.vertx.by;

import cn.geekcity.xiot.spec.by.Creator;
import io.vertx.core.json.JsonObject;


public class CreatorCodec {

    private CreatorCodec() {
    }

    public static JsonObject encode(Creator x) {
        return new JsonObject()
                .put("id", x.id())
                .put("name", x.name())
                .put("timestamp", x.timestamp());
    }

    public static Creator decode(JsonObject o) {
        if (o == null) {
            return null;
        }

        return new Creator()
                .id(o.getString("id"))
                .name(o.getString("name"))
                .timestamp(o.getInteger("timestamp"));
    }
}
