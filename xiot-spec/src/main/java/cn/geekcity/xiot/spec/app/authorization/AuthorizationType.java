package cn.geekcity.xiot.spec.app.authorization;

public enum AuthorizationType {

    UNDEFINED("undefined"),
    EVENTBUS("eventbus"),
    HTTP("http"),
    JWT("jwt");

    private final String string;

    AuthorizationType(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static AuthorizationType fromString(String s) {
        if (s != null) {
            for (AuthorizationType t : values()) {
                if (t.toString().equals(s)) {
                    return t;
                }
            }
        }

        return UNDEFINED;
    }
}
