package cn.geekcity.xiot.spec.definition.urn;

/**
 * only for console
 * @author ouyang
 */
public class UnitType extends Urn {

    public UnitType(String ns, String name, String value) {
        super(ns, UrnType.FORMAT, name, value);
    }

    public UnitType(String ns, String name, int value) {
        super(ns, UrnType.UNIT, name, value);
    }

    public UnitType(String string) {
        super(UrnType.UNIT, string, false);
    }

    public UnitType(String string, boolean exception) {
        super(UrnType.UNIT, string, exception);
    }

    public static UnitType parse(String string) {
        return new UnitType(string, true);
    }
}