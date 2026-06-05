package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.codec.vertx.operation.ArgumentOperationCodec;
import cn.geekcity.xiot.spec.rule.condition.EventCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.xid.EventID;
import io.vertx.core.json.JsonObject;

public class EventConditionCodec {

    public static JsonObject encode(EventCondition condition) {
        return new JsonObject()
                .put("type", "event-occurred")
                .put("eid", condition.eid().toString())
                .put("operator", ComparisonOperator.EQUAL.toString())
                .put("value", ArgumentOperationCodec.encode(true, condition.arguments().values()));
    }

    public static EventCondition decode(JsonObject o) {
        return new EventCondition(
                EventID.parse(o.getString("eid")),
                ArgumentOperationCodec.decode(o.getJsonObject("value")));
    }
}
