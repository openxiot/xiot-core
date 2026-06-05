package cn.geekcity.xiot.spec.definition.urn;

/**
 * @author ouyang
 */
public class ActionType extends Urn {

    public ActionType(String ns, String name, String value) {
        super(ns, UrnType.ACTION, name, value);
    }

    public ActionType(String ns, String name, int value) {
        super(ns, UrnType.ACTION, name, value);
    }

    public ActionType(String string) {
        super(UrnType.ACTION, string, false);
    }

    public ActionType(String string, boolean exception) {
        super(UrnType.ACTION, string, exception);
    }

    public static ActionType parse(String string) {
        return new ActionType(string, true);
    }
}