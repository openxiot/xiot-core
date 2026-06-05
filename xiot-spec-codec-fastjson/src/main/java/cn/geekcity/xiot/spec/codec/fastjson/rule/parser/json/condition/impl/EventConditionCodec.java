package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.codec.fastjson.operation.ArgumentOperationCodec;
import cn.geekcity.xiot.spec.rule.condition.EventCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.xid.EventID;
import com.alibaba.fastjson.JSONObject;

public class EventConditionCodec {

    public static JSONObject encode(EventCondition condition) {
        return new JSONObject()
                .fluentPut("type", "event-occurred")
                .fluentPut("eid", condition.eid().toString())
                .fluentPut("operator", ComparisonOperator.EQUAL.toString())
                .fluentPut("value", ArgumentOperationCodec.encode(true, condition.arguments().values()));
    }

    public static EventCondition decode(JSONObject o) {
        return new EventCondition(
                EventID.parse(o.getString("eid")),
                ArgumentOperationCodec.decode(o.getJSONObject("value")));
    }
}
