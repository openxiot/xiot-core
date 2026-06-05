package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.codec.generic.rule.RuleCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleAdded;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerRuleAddedCodec {

    private OwnerRuleAddedCodec() {
    }

    public static JSONObject encode(OwnerRuleAdded x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("rule", RuleCodec.encode(x.rule()));
        o.put("timestamp", x.timestamp());
		return o;
    }

    public static OwnerRuleAdded decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        JSONObject Automation = object.getJSONObject("rule");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnerRuleAdded(timestamp, appId, ownerId, userId, RuleCodec.decode(Automation));
    }
}
