package cn.geekcity.xiot.spec.codec.vertx.shadow;

import cn.geekcity.xiot.spec.shadow.Shadow;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public final class ShadowCodec {

    private ShadowCodec() {
    }

    public static List<Shadow> decode(JsonArray array) {
        List<Shadow> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                JsonObject o = array.getJsonObject(i);
                list.add(decode(o));
            }
        }

        return list;
    }

    public static Shadow decode(JsonObject o) {
        int siid = o.getInteger("siid", 0);
        int piid = o.getInteger("piid", 0);
        Object value = o.getValue("value");
        if (value instanceof JsonObject) {
            Object valueItem = ((JsonObject) value).getValue("value");
            if (valueItem != null) {
                value = valueItem;
            }
        }

        int status = o.getInteger("status", 0);
        String description = o.getString("description", "");
        Long timestamp = o.getLong("timestamp");

        return new Shadow(siid, piid, value).status(status).description(description).timestamp(timestamp);
    }

    public static JsonArray encode(Collection<Shadow> shadows) {
        List<JsonObject> list = new ArrayList<>();

        for (Shadow m : shadows) {
            list.add(encode(m));
        }

        return new JsonArray(list);
    }

    public static JsonObject encode(Shadow m) {
        JsonObject o = new JsonObject()
                .put("siid", m.siid())
                .put("piid", m.piid())
                .put("status", m.status());

        if (m.status() >= 0) {
            o.put("value", m.value());
        } else {
            o.put("description", m.description());
        }

        // 可选字段：为 null 不写键 —— 旧数据（无 timestamp）decode→encode 后仍与原文逐字相等
        if (m.timestamp() != null) {
            o.put("timestamp", m.timestamp());
        }

        return o;
    }
}
