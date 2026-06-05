package cn.geekcity.xiot.spec.xid;

import java.util.Objects;

public class ServiceID {

    private String did;
    private int siid;
    private boolean valid = true;

    public ServiceID(String string) {
        this(string, false);
    }

    public ServiceID(String value, boolean exception) {
        if (value == null) {
            fail("value is null", exception);
        } else {
            String[] id = value.split("\\.");
            if (id.length != 2) {
                fail("value invalid: " + value, exception);
            } else {
                this.did = id[0];

                try {
                    this.siid = Integer.parseInt(id[1]);
                } catch (NumberFormatException e) {
                    fail("value invalid: " + e.getMessage(), exception);
                }
            }
        }
    }

    public ServiceID(String deviceId, int siid) {
        this.did = deviceId;
        this.siid = siid;
    }

    public static ServiceID parse(String value) {
        return new ServiceID(value, true);
    }

    public boolean valid() {
        return valid;
    }

    public boolean invalid() {
        return ! valid;
    }

    public ServiceID did(String did) {
        this.did = did;
        return this;
    }

    public String did() {
        return did;
    }

    public int siid() {
        return siid;
    }

    @Override
    public String toString() {
        if (valid) {
            return did + '.' + siid;
        } else {
            return "";
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof ServiceID)) {
            return false;
        }

        ServiceID other = (ServiceID) o;

        return siid == other.siid &&
                Objects.equals(valid, other.valid) &&
                Objects.equals(did, other.did);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valid, did, siid);
    }

    private void fail(String msg, boolean exception) {
        if (exception) {
            throw new IllegalArgumentException(msg);
        }

        this.valid = false;
    }
}