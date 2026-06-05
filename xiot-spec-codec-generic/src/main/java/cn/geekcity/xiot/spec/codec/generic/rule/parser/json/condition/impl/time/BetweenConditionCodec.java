package cn.geekcity.xiot.spec.codec.generic.rule.parser.json.condition.impl.time;

import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.rule.condition.time.BetweenCondition;
import org.json.JSONObject;

public class BetweenConditionCodec {

//    public static JsonObject encode(BetweenCondition condition) {
//        return new JsonObject()
//                .put("type", "external")
//                .put("id", "@" + condition.id())
//                .put("operator", condition.operator().toString())
//                .put("value", condition.value().toString());
//    }

    public static BetweenCondition decode(JSONObject o) {
        ComparisonOperator operator = ComparisonOperator.fromString(o.optString("operator", ""));
        if (operator != ComparisonOperator.EQUAL) {
            throw new IllegalArgumentException("invalid operator: " + o);
        }

        String value = o.getString("value");
        return new BetweenCondition(value);
    }
}
