package cn.geekcity.xiot.spec.definition.urn;

public class GroupType extends Urn {

    public GroupType(String string) {
        super(UrnType.GROUP, string, false);
    }

    public GroupType(String string, boolean exception) {
        super(UrnType.GROUP, string, exception);
    }

    public static GroupType parse(String string) {
        return new GroupType(string, true);
    }
}