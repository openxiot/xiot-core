package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.codec.vertx.rule.RuleCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleChanged;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerRuleChangedCodec {

    private OwnerRuleChangedCodec() {
    }

    public static JsonObject encode(OwnerRuleChanged x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JsonObject rule = RuleCodec.encode(x.rule());
        o.put("rule", rule);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerRuleChanged decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        JsonObject rule = object.getJsonObject("rule");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerRuleChanged(timestamp, appId, ownerId, userId, RuleCodec.decode(rule));
    }
}
