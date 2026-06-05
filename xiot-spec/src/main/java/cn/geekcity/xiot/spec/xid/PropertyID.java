package cn.geekcity.xiot.spec.xid;

public class PropertyID extends XID3 {

    public PropertyID(String string) {
        super(string, false);
    }

    public PropertyID(String string, boolean exception) {
        super(string, exception);
    }

    public PropertyID(String deviceId, int siid, int piid) {
        super(deviceId, siid, piid);
    }

    public int piid() {
        return iid();
    }

    public static PropertyID parse(String value) {
        return new PropertyID(value, true);
    }
}