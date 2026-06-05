package cn.geekcity.xiot.spec.definition.urn;

public class EventType extends Urn {

    public EventType(String ns, String name, String value) {
        super(ns, UrnType.EVENT, name, value);
    }

    public EventType(String ns, String name, int value) {
        super(ns, UrnType.EVENT, name, value);
    }

    public EventType(String string) {
        super(UrnType.EVENT, string, false);
    }

    public EventType(String string, boolean exception) {
        super(UrnType.EVENT, string, exception);
    }

    public static EventType parse(String string) {
        return new EventType(string, true);
    }
}