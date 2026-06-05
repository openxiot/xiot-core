package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.codec.generic.summary.SummaryCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceSummaryChanged;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerDeviceSummaryChangedCodec {

    private OwnerDeviceSummaryChangedCodec() {
    }

    public static JSONObject encode(OwnerDeviceSummaryChanged x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("summary", SummaryCodec.encode(x.summary()));
        o.put("timestamp", x.timestamp());
		return o;
    }

    public static OwnerDeviceSummaryChanged decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        String did = object.optString("did", "");
        JSONObject summary = object.optJSONObject("summary");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnerDeviceSummaryChanged(timestamp, appId, ownerId, userId, did, SummaryCodec.decode(summary));
    }
}
