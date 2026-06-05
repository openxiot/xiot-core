package cn.geekcity.xiot.spec.rule;

public enum RuleFormat {

    UNDEFINE("undefined"),
    RDL("rdl"),
    JSON("json");

    final String value;

    RuleFormat(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return this.value;
    }

    public static RuleFormat of(String type) {
        for (RuleFormat item : values()) {
            if (item.toString().equals(type)) {
                return item;
            }
        }
        return RuleFormat.UNDEFINE;
    }
}