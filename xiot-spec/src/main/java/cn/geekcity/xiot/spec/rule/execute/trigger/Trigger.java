package cn.geekcity.xiot.spec.rule.execute.trigger;

import cn.geekcity.xiot.spec.xid.EventID;
import cn.geekcity.xiot.spec.xid.PropertyID;
import cn.geekcity.xiot.spec.xid.XID3;

public class Trigger {

    public enum Type {

        UNDEFINED("undefined"),

        PROPERTY("property"),

        EVENT("event");

        private final String string;

        Type(String string) {
            this.string = string;
        }

        @Override
        public String toString() {
            return string;
        }

        public static Type from(String s) {
            if (s != null) {
                for (Type t : values()) {
                    if (t.toString().equals(s)) {
                        return t;
                    }
                }
            }

            return UNDEFINED;
        }
    }

    private final String ruleId;
    private final XID3 xid;

    private final Type type;

    public Trigger(String ruleId, PropertyID pid) {
        this(ruleId, pid.did(), pid.siid(), pid.iid(), Type.PROPERTY);
    }

    public Trigger(String ruleId, EventID eid) {
        this(ruleId, eid.did(), eid.siid(), eid.iid(), Type.PROPERTY);
    }

    public Trigger(String ruleId, String did, int siid, int iid, String type) {
        this(ruleId, did, siid, iid, Type.from(type));
    }

    public Trigger(String ruleId, String did, int siid, int iid, Type type) {
        this.ruleId = ruleId;
        this.xid = new XID3(did, siid, iid);
        this.type = type;
    }

    public String ruleId() {
        return ruleId;
    }

    public String did() {
        return xid.did();
    }

    public Trigger did(String did) {
        this.xid.did(did);
        return this;
    }

    public int siid() {
        return xid.siid();
    }

    public int iid() {
        return xid.iid();
    }

    public XID3 xid() {
        return xid;
    }

    public Type type() {
        return type;
    }

    public String id() {
        return String.format("%s#%s#%s", ruleId, xid.toString(), type.toString());
    }
}
