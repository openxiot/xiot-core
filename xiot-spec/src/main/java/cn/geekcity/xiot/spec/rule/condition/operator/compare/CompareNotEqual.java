package cn.geekcity.xiot.spec.rule.condition.operator.compare;

public class CompareNotEqual implements Compare {

    @Override
    public boolean check(Object left, Object right) {
        if (left instanceof String && right instanceof String) {
            return ! left.equals(right);
        }

        if (left instanceof Integer && right instanceof Integer) {
            int v0 = (Integer) left;
            int v1 = (Integer) right;

            return v0 != v1;
        }

        return false;
    }
}
