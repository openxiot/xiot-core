package cn.geekcity.xiot.spec.definition.urn;

/**
 * only for console
 * @author ouyang
 */
public class FormatType extends Urn {

    public FormatType(String ns, String name, String value) {
        super(ns, UrnType.FORMAT, name, value);
    }

    public FormatType(String ns, String name, int value) {
        super(ns, UrnType.FORMAT, name, value);
    }

    public FormatType(String string) {
        super(UrnType.FORMAT, string, false);
    }

    public FormatType(String string, boolean exception) {
        super(UrnType.FORMAT, string, exception);
    }

    public static FormatType parse(String string) {
        return new FormatType(string, true);
    }
}