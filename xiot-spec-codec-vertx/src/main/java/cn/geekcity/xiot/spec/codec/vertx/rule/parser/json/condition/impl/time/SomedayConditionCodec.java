package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl.time;

import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.rule.condition.time.LegalDayCondition;
import io.vertx.core.json.JsonObject;

public class SomedayConditionCodec {

//    public static JsonObject encode(DayCondition condition) {
//        return new JsonObject()
//                .put("type", "external")
//                .put("id", "@" + condition.id())
//                .put("operator", condition.operator().toString())
//                .put("value", condition.day().toString());
//    }

    public static LegalDayCondition decode(JsonObject o) {
        ComparisonOperator operator = ComparisonOperator.fromString(o.getString("operator", ""));
        if (operator != ComparisonOperator.EQUAL) {
            throw new IllegalArgumentException("invalid operator: " + o);
        }

        String value = o.getString("value");
        return new LegalDayCondition(value);
    }
}
