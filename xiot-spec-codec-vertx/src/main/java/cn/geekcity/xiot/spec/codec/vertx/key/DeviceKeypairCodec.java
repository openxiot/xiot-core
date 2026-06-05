package cn.geekcity.xiot.spec.codec.vertx.key;

import cn.geekcity.xiot.spec.key.DeviceKeypair;
import io.vertx.core.json.JsonObject;

public final class DeviceKeypairCodec {

    private DeviceKeypairCodec() {
    }

    public static JsonObject encode(DeviceKeypair device) {
        return new JsonObject()
                .put("did", device.did())
                .put("ltsk", device.ltsk())
                .put("ltpk", device.ltpk())
                .put("seed", device.seed())
                .put("productId", device.productId())
                ;
    }

    public static DeviceKeypair decode(JsonObject o) {
        return new DeviceKeypair(
                o.getString("did", ""),
                o.getString("ltpk", ""),
                o.getString("ltsk", ""),
                o.getString("seed", ""),
                o.getString("productId", "")
        );
    }
}
