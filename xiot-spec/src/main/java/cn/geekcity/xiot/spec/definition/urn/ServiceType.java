package cn.geekcity.xiot.spec.definition.urn;

public class ServiceType extends Urn {

    public ServiceType(String ns, String name, String value) {
        super(ns, UrnType.SERVICE, name, value);
    }

    public ServiceType(String ns, String name, int value) {
        super(ns, UrnType.SERVICE, name, value);
    }

    public ServiceType(String string) {
        super(UrnType.SERVICE, string, false);
    }

    public ServiceType(String string, boolean exception) {
        super(UrnType.SERVICE, string, exception);
    }

    public static ServiceType parse(String string) {
        return new ServiceType(string, true);
    }
}