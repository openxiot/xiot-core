package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl.time;

import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.rule.condition.time.BetweenCondition;
import io.vertx.core.json.JsonObject;

public class BetweenConditionCodec {

//    public static JsonObject encode(BetweenCondition condition) {
//        return new JsonObject()
//                .put("type", "external")
//                .put("id", "@" + condition.id())
//                .put("operator", condition.operator().toString())
//                .put("value", condition.value().toString());
//    }

    public static BetweenCondition decode(JsonObject o) {
        ComparisonOperator operator = ComparisonOperator.fromString(o.getString("operator", ""));
        if (operator != ComparisonOperator.EQUAL) {
            throw new IllegalArgumentException("invalid operator: " + o);
        }

        String value = o.getString("value");
        return new BetweenCondition(value);
    }
}
