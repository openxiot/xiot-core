package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.codec.generic.summary.SummaryCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceSummaryChanged;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class DeviceSummaryChangedCodec {

    private DeviceSummaryChangedCodec() {
    }

    public static JSONObject encode(DeviceSummaryChanged x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("summary", SummaryCodec.encode(x.summary()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceSummaryChanged decode(JSONObject object) {
        String did = object.optString("did", "");
        JSONObject summary = object.optJSONObject("summary");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new DeviceSummaryChanged(timestamp, did).summary(SummaryCodec.decode(summary));
    }
}
