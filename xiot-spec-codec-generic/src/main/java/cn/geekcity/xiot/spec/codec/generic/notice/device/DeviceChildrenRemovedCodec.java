package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.notice.device.impl.DeviceChildrenRemoved;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class DeviceChildrenRemovedCodec {

    private DeviceChildrenRemovedCodec() {
    }

    public static JSONObject encode(DeviceChildrenRemoved x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("children", x.children());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceChildrenRemoved decode(JSONObject object) {
        List<String> children = new ArrayList<>();

        String did = object.optString("did", "");
        JSONArray array = object.optJSONArray("children");
        for (Object o : array) {
            if (o instanceof String) {
                children.add((String) o);
            }
        }

        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new DeviceChildrenRemoved(timestamp, did).children(children);
    }
}
