package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.time;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.rule.condition.time.BetweenCondition;
import com.alibaba.fastjson.JSONObject;

public class BetweenConditionCodec {

//    public static JSONObject encode(BetweenCondition condition) {
//        return new JSONObject()
//                .put("type", "external")
//                .put("id", "@" + condition.id())
//                .put("operator", condition.operator().toString())
//                .put("value", condition.value().toString());
//    }

    public static BetweenCondition decode(JSONObject o) {
        ComparisonOperator operator = ComparisonOperator.fromString(FastJsonUtil.getStringWithDefault(o, "operator", ""));
        if (operator != ComparisonOperator.EQUAL) {
            throw new IllegalArgumentException("invalid operator: " + o);
        }

        String value = o.getString("value");
        return new BetweenCondition(value);
    }
}
