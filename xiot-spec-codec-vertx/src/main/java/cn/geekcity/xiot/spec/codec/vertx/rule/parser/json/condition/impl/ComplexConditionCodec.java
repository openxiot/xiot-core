package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.ConditionCodec;
import cn.geekcity.xiot.spec.rule.condition.AbstractCondition;
import cn.geekcity.xiot.spec.rule.condition.ComplexCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.LogicalOperator;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.stream.Collectors;

public class ComplexConditionCodec {

    public static JsonArray encode(ComplexCondition c) {
        return new JsonArray(c.conditions().stream().map(ConditionCodec::encodeSimpleCondition).collect(Collectors.toList()));
    }

    public static String operator(ComplexCondition c) {
        return c.operator().toString();
    }

    public static ComplexCondition decode(JsonObject o) {
        JsonArray conditions = o.getJsonArray("conditions");
        LogicalOperator operator = LogicalOperator.fromString(o.getString("operator"));
        return decode(conditions, operator);
    }

    private static ComplexCondition decode(JsonArray conditions, LogicalOperator operator) {
        List<AbstractCondition> list = conditions.stream().filter(x -> x instanceof JsonObject).map(x -> ConditionCodec.decode((JsonObject) x)).collect(Collectors.toList());
        return new ComplexCondition(operator, list);
    }
}
