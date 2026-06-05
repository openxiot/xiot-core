package cn.geekcity.xiot.spec.xid;

public class ActionID extends XID3 {

    public ActionID(String string) {
        this(string, false);
    }

    public ActionID(String string, boolean exception) {
        super(string, exception);
    }

    public ActionID(String deviceId, int siid, int aiid) {
        super(deviceId, siid, aiid);
    }

    public int aiid() {
        return iid();
    }

    public static ActionID parse(String value) {
        return new ActionID(value, true);
    }
}