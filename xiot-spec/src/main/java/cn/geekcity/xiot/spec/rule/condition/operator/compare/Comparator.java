package cn.geekcity.xiot.spec.rule.condition.operator.compare;

import cn.geekcity.xiot.spec.rule.condition.operator.ComparisonOperator;

import java.util.HashMap;
import java.util.Map;

public class Comparator {

    private static final Map<ComparisonOperator, Compare> compares = new HashMap<>();

    static {
        compares.put(ComparisonOperator.EQUAL, new CompareEqual());
        compares.put(ComparisonOperator.GREATER, new CompareGreater());
        compares.put(ComparisonOperator.LESS, new CompareLess());
        compares.put(ComparisonOperator.GREATER_OR_EQUAL, new CompareGreaterOrEqual());
        compares.put(ComparisonOperator.LESS_OR_EQUAL, new CompareLessOrEqual());
        compares.put(ComparisonOperator.NOT_EQUAL, new CompareEqual());
    }

    public static boolean compare(ComparisonOperator operator, Object left, Object right) {
        Compare compare = compares.get(operator);
        if (compare == null) {
            return false;
        }

        return compare.check(left, right);
    }
}
