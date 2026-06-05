package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.rule.condition.PropertyCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.xid.PropertyID;
import com.alibaba.fastjson.JSONObject;

public class PropertyConditionCodec {

    public static JSONObject encode(PropertyCondition condition) {
        return new JSONObject()
                .fluentPut("type", "property-changed")
                .fluentPut("pid", condition.pid().toString())
                .fluentPut("operator", condition.operator().toString())
                .fluentPut("value", condition.value());
    }

    public static PropertyCondition decode(JSONObject o) {
        return new PropertyCondition(
                PropertyID.parse(o.getString("pid")),
                ComparisonOperator.fromString(o.getString("operator")),
                o.get("value"));
    }
}
