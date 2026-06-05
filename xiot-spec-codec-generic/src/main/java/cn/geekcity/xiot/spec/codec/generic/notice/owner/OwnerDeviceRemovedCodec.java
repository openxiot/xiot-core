package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceRemoved;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerDeviceRemovedCodec {

    private OwnerDeviceRemovedCodec() {
    }

    public static JSONObject encode(OwnerDeviceRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("timestamp", x.timestamp());
		return o;
    }

    public static OwnerDeviceRemoved decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        String did = object.optString("did", "");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnerDeviceRemoved(timestamp, appId, ownerId, userId, did);
    }
}
