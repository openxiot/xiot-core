package cn.geekcity.xiot.spec.codec.generic.by;

import cn.geekcity.xiot.spec.by.Updater;
import org.json.JSONObject;

public class UpdaterCodec {

    private UpdaterCodec() {
    }

    public static JSONObject encode(Updater x) {
        return new JSONObject()
                .put("id", x.id())
                .put("name", x.name())
                .put("timestamp", x.timestamp());
    }

    public static Updater decode(JSONObject o) {
        if (o == null) {
            return null;
        }

        return new Updater()
                .id(o.getString("id"))
                .name(o.getString("name"))
                .timestamp(o.getLong("timestamp"));
    }
}
