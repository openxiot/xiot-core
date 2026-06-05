package cn.geekcity.zcl.spec.definition.type;

public class AttributeType extends Urn {

    public AttributeType(String string) {
        super(UrnType.ATTRIBUTE, string, false);
    }

    public AttributeType(String string, boolean exception) {
        super(UrnType.ATTRIBUTE, string, exception);
    }

    public static AttributeType parse(String string) {
        return new AttributeType(string, true);
    }
}