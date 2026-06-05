package cn.geekcity.xiot.spec.definition.urn;

public class PropertyType extends Urn {

    public PropertyType(String ns, String name, String value) {
        super(ns, UrnType.PROPERTY, name, value);
    }

    public PropertyType(String ns, String name, int value) {
        super(ns, UrnType.PROPERTY, name, value);
    }

    public PropertyType(String string) {
        super(UrnType.PROPERTY, string, false);
    }

    public PropertyType(String string, boolean exception) {
        super(UrnType.PROPERTY, string, exception);
    }

    public static PropertyType parse(String string) {
        return new PropertyType(string, true);
    }
}