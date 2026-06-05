package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.codec.generic.device.DeviceCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceChildrenAdded;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class DeviceChildrenAddedCodec {

    private DeviceChildrenAddedCodec() {
    }

    public static JSONObject encode(DeviceChildrenAdded x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("children", DeviceCodec.encode(x.children()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceChildrenAdded decode(JSONObject object) {
        String did = object.optString("did", "");
        JSONArray array = object.optJSONArray("children");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new DeviceChildrenAdded(timestamp, did).children(DeviceCodec.decode(array));
    }
}
