package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.codec.vertx.device.DeviceCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceRootActive;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class DeviceRootActiveCodec {

    private DeviceRootActiveCodec() {
    }

    public static JsonObject encode(DeviceRootActive x) {
        JsonObject o = new JsonObject();
        o.put("did", x.did());
        o.put("children", DeviceCodec.encode(x.children()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceRootActive decode(JsonObject object) {
        String did = object.getString("did", "");
        JsonArray array = object.getJsonArray("children", new JsonArray());
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DeviceRootActive(timestamp, did).children(DeviceCodec.decode(array));
    }
}
