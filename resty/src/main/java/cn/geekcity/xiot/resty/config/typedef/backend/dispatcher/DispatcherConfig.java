package cn.geekcity.xiot.resty.config.typedef.backend.dispatcher;

public interface DispatcherConfig {

    enum Type {
        EVENTBUS("eventbus"),
        HTTP("http");

        final String value;

        Type(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }

        public static Type fromString(String s) {
            if (s != null) {
                for (Type t : values()) {
                    if (t.toString().equals(s)) {
                        return t;
                    }
                }
            }

            return EVENTBUS;
        }
    }

    Type type();
}
