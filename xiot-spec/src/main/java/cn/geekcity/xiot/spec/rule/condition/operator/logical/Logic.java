package cn.geekcity.xiot.spec.rule.condition.operator.logical;

import cn.geekcity.xiot.spec.rule.condition.operator.LogicalOperator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Logic {

    private static final Map<LogicalOperator, Logical> logics = new HashMap<>();

    static {
        logics.put(LogicalOperator.AND, new LogicalAND());
        logics.put(LogicalOperator.OR, new LogicalOR());
    }

    public static boolean check(LogicalOperator operator, List<Boolean> values) {
        Logical logical = logics.get(operator);
        if (logical == null) {
            return false;
        }

        return logical.check(values);
    }
}
