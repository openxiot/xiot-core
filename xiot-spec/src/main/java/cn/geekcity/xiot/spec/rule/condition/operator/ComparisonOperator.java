package cn.geekcity.xiot.spec.rule.condition.operator;

public enum ComparisonOperator {

    UNDEFINED("?"),
    EQUAL("=="),
    GREATER(">"),
    LESS("<"),
    GREATER_OR_EQUAL(">="),
    LESS_OR_EQUAL("<="),
    NOT_EQUAL("!=");

    private final String value;

    ComparisonOperator(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }

    public static ComparisonOperator fromString(String s) {
        if (s != null) {
            for (ComparisonOperator t : values()) {
                if (t.toString().equals(s)) {
                    return t;
                }
            }
        }

        return UNDEFINED;
    }
}
