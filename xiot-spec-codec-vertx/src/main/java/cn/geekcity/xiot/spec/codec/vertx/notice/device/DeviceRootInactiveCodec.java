package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.notice.device.impl.DeviceRootInactive;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class DeviceRootInactiveCodec {

    private DeviceRootInactiveCodec() {
    }

    public static JsonObject encode(DeviceRootInactive x) {
        JsonObject o = new JsonObject();
        o.put("did", x.did());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceRootInactive decode(JsonObject object) {
        String did = object.getString("did", "");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DeviceRootInactive(timestamp, did);
    }
}
