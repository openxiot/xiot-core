package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.codec.generic.somewhere.SomewhereCodec;
import cn.geekcity.xiot.spec.codec.generic.summary.SummaryCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceAdded;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerDeviceAddedCodec {

    private OwnerDeviceAddedCodec() {
    }

    public static JSONObject encode(OwnerDeviceAdded x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("summary", SummaryCodec.encode(x.summary()));
        o.put("timestamp", x.timestamp());

        if (x.somewhere() != null) {
            o.put("somewhere", SomewhereCodec.encode(x.somewhere()));
        }

		return o;
    }

    public static OwnerDeviceAdded decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        String did = object.optString("did", "");
        JSONObject summary = object.optJSONObject("summary");
        JSONObject somewhere = object.optJSONObject("somewhere", null);

        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());

        return new OwnerDeviceAdded(
                timestamp,
                appId,
                ownerId,
                userId,
                did,
                SummaryCodec.decode(summary),
                SomewhereCodec.decode(somewhere)
        );
    }
}
