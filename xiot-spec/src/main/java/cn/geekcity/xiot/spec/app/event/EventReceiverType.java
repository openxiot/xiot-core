package cn.geekcity.xiot.spec.app.event;

public enum EventReceiverType {

    UNDEFINED("undefined"),
    EVENTBUS("eventbus"),
    HTTP("http"),
    KAFKA("kafka");

    private final String string;

    EventReceiverType(String string) {
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public static EventReceiverType fromString(String s) {
        if (s != null) {
            for (EventReceiverType t : values()) {
                if (t.toString().equals(s)) {
                    return t;
                }
            }
        }

        return UNDEFINED;
    }
}
