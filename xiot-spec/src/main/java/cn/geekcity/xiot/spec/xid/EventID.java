package cn.geekcity.xiot.spec.xid;

public class EventID extends XID3 {

    public EventID(String string) {
        super(string, false);
    }

    public EventID(String string, boolean exception) {
        super(string, exception);
    }

    public EventID(String deviceId, int siid, int eiid) {
        super(deviceId, siid, eiid);
    }

    public int eiid() {
        return iid();
    }

    public static EventID parse(String value) {
        return new EventID(value, true);
    }
}
