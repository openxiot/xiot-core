package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.time;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.rule.condition.time.ClockCondition;
import com.alibaba.fastjson.JSONObject;

public class ClockConditionCodec {

    public static ClockCondition decode(JSONObject o) {
        ComparisonOperator operator = ComparisonOperator.fromString(FastJsonUtil.getStringWithDefault(o, "operator", ""));
        if (operator != ComparisonOperator.EQUAL) {
            throw new IllegalArgumentException("invalid operator: " + o);
        }

        String value = o.getString("value");
        return new ClockCondition(value);
    }
}
