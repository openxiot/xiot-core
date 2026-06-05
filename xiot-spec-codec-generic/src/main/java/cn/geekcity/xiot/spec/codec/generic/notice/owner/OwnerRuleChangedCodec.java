package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.codec.generic.rule.RuleCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleChanged;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerRuleChangedCodec {

    private OwnerRuleChangedCodec() {
    }

    public static JSONObject encode(OwnerRuleChanged x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("rule", RuleCodec.encode(x.rule()));
        o.put("timestamp", x.timestamp());
		return o;
    }

    public static OwnerRuleChanged decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        JSONObject Automation = object.getJSONObject("rule");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnerRuleChanged(timestamp, appId, ownerId, userId, RuleCodec.decode(Automation));
    }
}
