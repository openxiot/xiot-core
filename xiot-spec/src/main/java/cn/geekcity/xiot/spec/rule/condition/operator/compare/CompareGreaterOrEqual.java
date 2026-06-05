package cn.geekcity.xiot.spec.rule.condition.operator.compare;

public class CompareGreaterOrEqual implements Compare {

    @Override
    public boolean check(Object left, Object right) {
        if (left instanceof Integer && right instanceof Integer) {
            int v0 = (Integer) left;
            int v1 = (Integer) right;
            return v0 >= v1;
        }

        if (left instanceof Float && right instanceof Float) {
            float v0 = (Float) left;
            float v1 = (Float) right;
            return (v0 - v1) > 0.00000001f;
        }

        if (left instanceof Double && right instanceof Double) {
            double v0 = (Double) left;
            double v1 = (Double) right;
            return (v0 - v1) > 0.000000000000001f;
        }

        return false;
    }
}
