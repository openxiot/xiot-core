package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.codec.generic.device.DeviceCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceRootActive;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class DeviceRootActiveCodec {

    private DeviceRootActiveCodec() {
    }

    public static JSONObject encode(DeviceRootActive x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("children", DeviceCodec.encode(x.children()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceRootActive decode(JSONObject object) {
        String did = object.optString("did", "");
        JSONArray array = object.optJSONArray("children");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new DeviceRootActive(timestamp, did).children(DeviceCodec.decode(array));
    }
}
