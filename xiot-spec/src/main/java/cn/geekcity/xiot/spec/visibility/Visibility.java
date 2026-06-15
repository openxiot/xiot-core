package cn.geekcity.xiot.spec.visibility;

public enum Visibility {

    /**
     * undefined
     */
    UNDEFINED("undefined"),

    /**
     * public
     */
    PUBLIC("public"),

    /**
     * private
     */
    PRIVATE("private"),;


    private final String string;

    Visibility(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static Visibility of(String s) {
        if (s != null) {
            for (Visibility t : values()) {
                if (t.toString().equals(s)) {
                    return t;
                }
            }
        }

        return UNDEFINED;
    }
}
