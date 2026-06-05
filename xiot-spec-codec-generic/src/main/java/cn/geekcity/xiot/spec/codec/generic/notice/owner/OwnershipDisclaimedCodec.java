package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.notice.owner.impl.OwnershipDisclaimed;
import org.json.JSONObject;

/**
 * @author ouyang
 */
@Deprecated
public final class OwnershipDisclaimedCodec {

    private OwnershipDisclaimedCodec() {
    }

    public static JSONObject encode(OwnershipDisclaimed x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("timestamp", x.timestamp());
		return o;
    }

    public static OwnershipDisclaimed decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        String did = object.optString("did", "");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnershipDisclaimed(timestamp, appId, ownerId, userId, did);
    }
}
