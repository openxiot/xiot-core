package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.time;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.rule.condition.time.CustomDayCondition;
import com.alibaba.fastjson.JSONObject;

public class DayConditionCodec {

//    public static JSONObject encode(DayCondition condition) {
//        return new JSONObject()
//                .put("type", "external")
//                .put("id", "@" + condition.id())
//                .put("operator", condition.operator().toString())
//                .put("value", condition.day().toString());
//    }

    public static CustomDayCondition decode(JSONObject o) {
        ComparisonOperator operator = ComparisonOperator.fromString(FastJsonUtil.getStringWithDefault(o, "operator", ""));
        if (operator != ComparisonOperator.EQUAL) {
            throw new IllegalArgumentException("invalid operator: " + o);
        }

        String value = o.getString("value");
        return new CustomDayCondition(value);
    }
}
