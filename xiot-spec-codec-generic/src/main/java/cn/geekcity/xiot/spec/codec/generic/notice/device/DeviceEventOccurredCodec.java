package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.codec.generic.operation.EventOperationCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceEventOccurred;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class DeviceEventOccurredCodec {

    private DeviceEventOccurredCodec() {
    }

    public static JSONObject encode(DeviceEventOccurred x) {
        JSONObject o = new JSONObject();
        o.put("event", EventOperationCodec.QUERY.encode(x.event()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceEventOccurred decode(JSONObject object) {
        JSONObject event = object.optJSONObject("event");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new DeviceEventOccurred(timestamp, EventOperationCodec.QUERY.decode(event));
    }
}