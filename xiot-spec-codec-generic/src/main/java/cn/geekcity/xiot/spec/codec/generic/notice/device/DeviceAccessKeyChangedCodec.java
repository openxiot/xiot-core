package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.notice.device.impl.DeviceAccessKeyChanged;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class DeviceAccessKeyChangedCodec {

    private DeviceAccessKeyChangedCodec() {
    }

    public static JSONObject encode(DeviceAccessKeyChanged x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("key", x.key());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceAccessKeyChanged decode(JSONObject object) {
        String did = object.optString("did", "");
        String key = object.optString("key", "");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
        return new DeviceAccessKeyChanged(timestamp, did, key);
    }
}
