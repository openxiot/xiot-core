package cn.geekcity.xiot.spec.registry.accesspoint;

public interface AccessPoint {
    enum Type {

        UNDEFINED("undefined"),
        EVENTBUS("eventbus"),
        HTTP("http");

        private final String string;

        Type(String string) {
            this.string = string;
        }

        @Override
        public String toString() {
            return this.string;
        }

        public static Type fromString(String s) {
            if (s != null) {
                for (Type t : values()) {
                    if (t.toString().equals(s)) {
                        return t;
                    }
                }
            }

            return UNDEFINED;
        }
    }

    Type type();
}
