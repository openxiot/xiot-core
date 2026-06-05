package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.time.BetweenConditionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.time.ClockConditionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.time.DayConditionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.time.SomedayConditionCodec;
import cn.geekcity.xiot.spec.rule.condition.ExternalCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import com.alibaba.fastjson.JSONObject;

public class ExternalConditionCodec {

    public static JSONObject encode(ExternalCondition condition) {
        return new JSONObject()
                .fluentPut("type", "external")
                .fluentPut("id", "@" + condition.id())
                .fluentPut("operator", condition.operator().toString())
                .fluentPut("value", condition.value().toString());
    }

    public static ExternalCondition decode(JSONObject o) {
        String id = o.getString("id");
        switch (id) {
            case "@between":
                return BetweenConditionCodec.decode(o);

            case "@someday":
                return SomedayConditionCodec.decode(o);

            case "@day":
                return DayConditionCodec.decode(o);

            case "@clock":
                return ClockConditionCodec.decode(o);

            default:
                return decodeOther(o);
        }
    }

    private static ExternalCondition decodeOther(JSONObject o) {
        String id = o.getString("id");
        ComparisonOperator operator = ComparisonOperator.fromString(o.getString("operator"));
        Object value = o.get("value");
        return new ExternalCondition(id, operator, value);
    }
}
