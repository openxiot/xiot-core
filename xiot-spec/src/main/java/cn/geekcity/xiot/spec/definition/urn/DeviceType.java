package cn.geekcity.xiot.spec.definition.urn;

public class DeviceType extends Urn {

    public DeviceType(String ns, String name, String value) {
        super(ns, UrnType.DEVICE, name, value);
    }

    public DeviceType(String ns, String name, int value) {
        super(ns, UrnType.DEVICE, name, value);
    }

    public DeviceType(String string) {
        super(UrnType.DEVICE, string, false);
    }

    public DeviceType(String string, boolean exception) {
        super(UrnType.DEVICE, string, exception);
    }

    public static DeviceType parse(String string) {
        return new DeviceType(string, true);
    }
}