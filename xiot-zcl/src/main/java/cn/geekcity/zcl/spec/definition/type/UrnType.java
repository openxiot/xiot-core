package cn.geekcity.zcl.spec.definition.type;

/**
 * @author ouyang
 */
public enum UrnType {

    /**
     * undefined
     */
    UNDEFINED("undefined"),

    /**
     * cluster
     */
    CLUSTER("cluster"),

    /**
     * attribute
     */
    ATTRIBUTE("attribute");

    private final String string;

    UrnType(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static UrnType fromString(String s) {
        if (s != null) {
            for (UrnType t : values()) {
                if (t.toString().equals(s)) {
                    return t;
                }
            }
        }

        return UNDEFINED;
    }
}