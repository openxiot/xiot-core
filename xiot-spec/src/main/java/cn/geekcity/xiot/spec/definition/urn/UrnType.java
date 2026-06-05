package cn.geekcity.xiot.spec.definition.urn;

/**
 * @author ouyang
 */
public enum UrnType {

    /**
     * undefined
     */
    UNDEFINED("undefined"),

    /**
     * property
     */
    PROPERTY("property"),

    /**
     * action
     */
    ACTION("action"),

    /**
     * event
     */
    EVENT("event"),

    /**
     * service
     */
    SERVICE("service"),

    /**
     * device
     */
    DEVICE("device"),

    /**
     * group
     */
    GROUP("group"),

    /**
     * format, only for console
     */
    FORMAT("format"),

    /**
     * unit, only for console
     */
    UNIT("unit");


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