package cn.geekcity.xiot.spec.codec.generic.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.rule.condition.PropertyCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.xid.PropertyID;
import org.json.JSONObject;

public class PropertyConditionCodec {

    public static JSONObject encode(PropertyCondition condition) {
        return new JSONObject()
                .put("type", "property-changed")
                .put("pid", condition.pid().toString())
                .put("operator", condition.operator().toString())
                .put("value", condition.value());
    }

    public static PropertyCondition decode(JSONObject o) {
        return new PropertyCondition(
                PropertyID.parse(o.getString("pid")),
                ComparisonOperator.fromString(o.getString("operator")),
                o.get("value"));
    }
}
