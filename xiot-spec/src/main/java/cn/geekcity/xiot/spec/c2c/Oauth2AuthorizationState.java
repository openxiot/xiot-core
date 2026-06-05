package cn.geekcity.xiot.spec.c2c;

public enum Oauth2AuthorizationState {

    /**
     * undefined
     */
    UNDEFINED("undefined"),
    /**
     * 已授权
     */
    AUTHORIZED("authorized"),
    /**
     * 未授权
     */
    UNAUTHORIZED("unauthorized"),
    /**
     * 授权过期
     */
    EXPIRED("expired"),
    ;

    private final String string;

    Oauth2AuthorizationState(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static Oauth2AuthorizationState fromString(String s) {
        for (Oauth2AuthorizationState t : values()) {
            if (t.toString().equals(s)) {
                return t;
            }
        }
        return UNDEFINED;
    }
}
