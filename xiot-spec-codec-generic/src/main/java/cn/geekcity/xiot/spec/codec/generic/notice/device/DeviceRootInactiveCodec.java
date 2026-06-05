package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.notice.device.impl.DeviceRootInactive;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class DeviceRootInactiveCodec {

    private DeviceRootInactiveCodec() {
    }

    public static JSONObject encode(DeviceRootInactive x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceRootInactive decode(JSONObject object) {
        String did = object.optString("did", "");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new DeviceRootInactive(timestamp, did);
    }
}
