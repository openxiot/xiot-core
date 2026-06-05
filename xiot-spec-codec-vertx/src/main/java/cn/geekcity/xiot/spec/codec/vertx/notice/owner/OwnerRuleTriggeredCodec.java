package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleTriggered;
import io.vertx.core.json.JsonObject;

public final class OwnerRuleTriggeredCodec {

    private OwnerRuleTriggeredCodec() {
    }

    public static JsonObject encode(OwnerRuleTriggered x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("ruleId", x.ruleId());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerRuleTriggered decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        String ruleId = object.getString("ruleId");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerRuleTriggered(timestamp, appId, ownerId, userId, ruleId);
    }
}
