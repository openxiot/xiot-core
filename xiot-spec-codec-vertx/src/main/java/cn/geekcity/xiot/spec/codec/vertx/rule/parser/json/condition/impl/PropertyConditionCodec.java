package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.rule.condition.PropertyCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;
import cn.geekcity.xiot.spec.xid.PropertyID;
import io.vertx.core.json.JsonObject;

public class PropertyConditionCodec {

    public static JsonObject encode(PropertyCondition condition) {
        return new JsonObject()
                .put("type", "property-changed")
                .put("pid", condition.pid().toString())
                .put("operator", condition.operator().toString())
                .put("value", condition.value());
    }

    public static PropertyCondition decode(JsonObject o) {
        return new PropertyCondition(
                PropertyID.parse(o.getString("pid")),
                ComparisonOperator.fromString(o.getString("operator")),
                o.getValue("value"));
    }
}
