package cn.geekcity.xiot.xcp.stanza.iq;

public enum IQType {

    UNDEFINED("undefined"),
    QUERY("query"),
    RESULT("result"),
    ERROR("error");

    private final String string;

    IQType(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static IQType from(String string) {
        for (IQType v : values()) {
            if (v.toString().equals(string)) {
                return v;
            }
        }

        return UNDEFINED;
    }
}