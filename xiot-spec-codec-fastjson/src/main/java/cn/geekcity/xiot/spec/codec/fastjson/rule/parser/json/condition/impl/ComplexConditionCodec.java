package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl;

import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.ConditionCodec;
import cn.geekcity.xiot.spec.rule.condition.AbstractCondition;
import cn.geekcity.xiot.spec.rule.condition.ComplexCondition;
import cn.geekcity.xiot.spec.rule.condition.operator.LogicalOperator;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ComplexConditionCodec {

    public static JSONArray encode(ComplexCondition c) {
        JSONArray array = new JSONArray();

        for (AbstractCondition condition : c.conditions()) {
            array.add(ConditionCodec.encodeSimpleCondition(condition));
        }

        return array;    }

    public static String operator(ComplexCondition c) {
        return c.operator().toString();
    }

    public static ComplexCondition decode(JSONObject o) {
        JSONArray conditions = o.getJSONArray("conditions");
        LogicalOperator operator = LogicalOperator.fromString(o.getString("operator"));
        return decode(conditions, operator);
    }

    private static ComplexCondition decode(JSONArray conditions, LogicalOperator operator) {
        List<AbstractCondition> list = new ArrayList<>();

        for (Object x : conditions) {
            if (x instanceof JSONObject) {
                list.add(ConditionCodec.decode((JSONObject) x));
            }
        }

        return new ComplexCondition(operator, list);
    }
}
