package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.notice.device.impl.DeviceAccessKeyChanged;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class DeviceAccessKeyChangedCodec {

    private DeviceAccessKeyChangedCodec() {
    }

    public static JsonObject encode(DeviceAccessKeyChanged x) {
        JsonObject o = new JsonObject();
        o.put("did", x.did());
        o.put("key", x.key());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceAccessKeyChanged decode(JsonObject object) {
        String did = object.getString("did", "");
        String key = object.getString("key", "");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DeviceAccessKeyChanged(timestamp, did, key);
    }
}
