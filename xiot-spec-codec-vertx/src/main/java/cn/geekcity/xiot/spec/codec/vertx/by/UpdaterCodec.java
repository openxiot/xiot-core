package cn.geekcity.xiot.spec.codec.vertx.by;

import cn.geekcity.xiot.spec.by.Updater;
import io.vertx.core.json.JsonObject;

public class UpdaterCodec {

    private UpdaterCodec() {
    }

    public static JsonObject encode(Updater x) {
        return new JsonObject()
                .put("id", x.id())
                .put("name", x.name())
                .put("timestamp", x.timestamp());
    }

    public static Updater decode(JsonObject o) {
        if (o == null) {
            return null;
        }

        return new Updater()
                .id(o.getString("id"))
                .name(o.getString("name"))
                .timestamp(o.getInteger("timestamp"));
    }
}
