package cn.geekcity.xiot.xcp.stanza;

public enum StanzaType {

    UNDEFINED("undefined"),
    IQ("iq"),
    MESSAGE("message");

    private final String string;

    StanzaType(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static StanzaType from(String string) {
        for (StanzaType v : values()) {
            if (v.toString().equals(string)) {
                return v;
            }
        }

        return UNDEFINED;
    }
}
