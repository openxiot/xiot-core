package cn.geekcity.xiot.spec.xid;

import java.util.Objects;

public class XID3 {

    private String did;
    private int siid;
    private int iid;
    private boolean valid = true;

    public XID3() {
    }

    public XID3(String did, int siid, int iid) {
        this.did = did;
        this.siid = siid;
        this.iid = iid;
    }

    public XID3(String value) {
        this(value, false);
    }

    public XID3(String value, boolean exception) {
        if (value == null) {
            fail("value is null", exception);
        } else {
            String[] id = value.split("\\.");
            if (id.length != 3) {
                fail("value invalid: " + value, exception);
            } else {
                this.did = id[0];

                try {
                    this.siid = Integer.parseInt(id[1]);
                    this.iid = Integer.parseInt(id[2]);
                } catch (NumberFormatException e) {
                    fail("value invalid: " + e.getMessage(), exception);
                }
            }
        }
    }

    private void fail(String msg, boolean exception) {
        if (exception) {
            throw new IllegalArgumentException(msg);
        }

        this.valid = false;
    }

    public boolean valid() {
        return valid;
    }

    public boolean invalid() {
        return ! valid;
    }

    public XID3 did(String did) {
        this.did = did;
        return this;
    }

    public String did() {
        return did;
    }

    public int siid() {
        return siid;
    }

    public int iid() {
        return iid;
    }


    @Override
    public String toString() {
        if (invalid()) {
            return "";
        }
        else {
            return did + '.' + siid + '.' + iid;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof XID3)) {
            return false;
        }

        XID3 other = (XID3) o;

        return siid == other.siid &&
                iid == other.iid &&
                Objects.equals(valid, other.valid) &&
                Objects.equals(did, other.did);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valid, did, siid, iid);
    }
}