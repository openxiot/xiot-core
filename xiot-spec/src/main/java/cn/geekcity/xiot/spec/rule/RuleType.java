package cn.geekcity.xiot.spec.rule;

public enum RuleType {

    UNDEFINE,
    MANUAL,
    TIMER,
    AUTOMATION,
    INTERACTION,
}

//public enum RuleType {
//
//    MANUAL("manual"),
//    TIMER("timer"),
//    AUTOMATION("automation"),
//    UNDEFINE("undefine");
//
//    private final String string;
//
//    RuleType(String string) {
//        this.string = string;
//    }
//
//    @Override
//    public String toString() {
//        return string;
//    }
//
//    public static RuleType fromString(String type) {
//        for (RuleType item : values()) {
//            if (item.toString().equals(type)) {
//                return item;
//            }
//        }
//        return RuleType.UNDEFINE;
//    }
//}
