package cn.geekcity.xiot.spec.codec.generic.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.codec.generic.operation.ArgumentOperationCodec;
import cn.geekcity.xiot.spec.rule.condition.EventCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.xid.EventID;
import org.json.JSONObject;

public class EventConditionCodec {

    public static JSONObject encode(EventCondition condition) {
        return new JSONObject()
                .put("type", "event-occurred")
                .put("eid", condition.eid().toString())
                .put("operator", ComparisonOperator.EQUAL.toString())
                .put("value", ArgumentOperationCodec.encode(true, condition.arguments().values()));
    }

    public static EventCondition decode(JSONObject o) {
        return new EventCondition(
                EventID.parse(o.getString("eid")),
                ArgumentOperationCodec.decode(o.getJSONObject("value")));
    }
}
