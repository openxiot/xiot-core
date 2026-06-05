package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleRemoved;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerRuleRemovedCodec {

    private OwnerRuleRemovedCodec() {
    }

    public static JSONObject encode(OwnerRuleRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("ruleId", x.ruleId());
        o.put("timestamp", x.timestamp());
		return o;
    }

    public static OwnerRuleRemoved decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        String ruleId = object.optString("ruleId", "");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnerRuleRemoved(timestamp, appId, ownerId, userId, ruleId);
    }
}
