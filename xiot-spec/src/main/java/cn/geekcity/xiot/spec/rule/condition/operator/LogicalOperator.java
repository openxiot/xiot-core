package cn.geekcity.xiot.spec.rule.condition.operator;

public enum LogicalOperator {

    UNDEFINED("?"),
    AND("&&"),
    OR("||");
//    NOT("!");

    private final String value;

    LogicalOperator(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }

    public static LogicalOperator fromString(String s) {
        if (s != null) {
            for (LogicalOperator t : values()) {
                if (t.toString().equals(s)) {
                    return t;
                }
            }
        }

        return UNDEFINED;
    }
}
