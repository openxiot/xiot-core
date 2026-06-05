package cn.geekcity.xiot.spec.lifecycle;

public enum Lifecycle {

    UNDEFINED("undefined"),
    DEVELOPMENT("development"),
    PREVIEW("preview"),
    RELEASED("released");

    private final String value;

    Lifecycle(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return this.value;
    }

    public static Lifecycle fromString(String s) {
        if (s != null) {
            for (Lifecycle t : values()) {
                if (t.toString().equals(s)) {
                    return t;
                }
            }
        }

        return UNDEFINED;
    }
}
