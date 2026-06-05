package cn.geekcity.xiot.spec.codec.generic.key;

import cn.geekcity.xiot.spec.key.DeviceKeypair;
import org.json.JSONObject;

public final class DeviceKeypairCodec {

    private DeviceKeypairCodec() {
    }

    public static JSONObject encode(DeviceKeypair device) {
        return new JSONObject()
                .put("did", device.did())
                .put("ltsk", device.ltsk())
                .put("ltpk", device.ltpk())
                .put("seed", device.seed())
                .put("productId", device.productId())
                ;
    }

    public static DeviceKeypair decode(JSONObject o) {
        return new DeviceKeypair(
                o.optString("did", ""),
                o.optString("ltpk", ""),
                o.optString("ltsk", ""),
                o.optString("seed", ""),
                o.optString("productId", "")
        );
    }
}
