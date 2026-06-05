package cn.geekcity.xiot.spec.operation;

import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.PropertyID;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/**
 * @author ouyang
 */
public class PropertyOperation extends AbstractOperation {

    private PropertyID pid;
    private Object value;
    private boolean argumentsCompact = false;

    public PropertyOperation() {
    }

    public PropertyOperation(PropertyOperation other) {
        this(new PropertyID(other.pid().did(), other.siid(), other.iid()), other.value);
        this.argumentsCompact = other.argumentsCompact;
    }

    public PropertyOperation(String did, int siid, int piid) {
        this.pid = new PropertyID(did, siid, piid);
    }

    public PropertyOperation(String did, int siid, int piid, Object value) {
        this(new PropertyID(did, siid, piid), value);
    }

//    public PropertyOperation(String did, Shadow shadow) {
//        this(new PropertyID(did, shadow.siid(), shadow.piid()), shadow.value());
//    }

    public PropertyOperation(String pid, Object value) {
        this(new PropertyID(pid), value);
    }

    public PropertyOperation(String did, int siid, int piid, int status, String description) {
        super(status, description);
        this.pid = new PropertyID(did, siid, piid);
    }

    public PropertyOperation(PropertyID pid, Object value) {
        this.pid = pid;
        this.value = value;
    }

    public PropertyOperation did(String did) {
        this.pid.did(did);
        return this;
    }

    public PropertyOperation error(int status, String description) {
        this.status(status);
        this.description(description);
        return this;
    }

    @Override
    public String did() {
        return pid.did();
    }

    @Override
    public int siid() {
        return pid.siid();
    }

    @Override
    public int iid() {
        return pid.iid();
    }

    public PropertyOperation(String pid) {
        this.pid = new PropertyID(pid);
        if (this.pid.invalid()) {
            this.status(Status.PID_INVALID);
        }
    }

    public PropertyOperation(PropertyID pid) {
        this.pid = pid;
    }

    public PropertyID pid() {
        return pid;
    }

    public Object value() {
        return value;
    }

    public PropertyOperation value(Object value) {
        this.value = value;
        return this;
    }

    public PropertyOperation value(Object ... value) {
        this.value = new ArrayList<>(Arrays.asList(value));
        return this;
    }

    public boolean argumentsCompact() {
        return argumentsCompact;
    }

    public PropertyOperation argumentsCompact(boolean argumentsCompact) {
        this.argumentsCompact = argumentsCompact;
        return this;
    }

    @Override
    public String toString() {
        return toString(true, false);
    }

    @Override
    public String toString(boolean pretty, boolean tab) {
        StringBuilder b = new StringBuilder();

        if (tab) {
            b.append("    ");
        }

        b.append(pid);
        b.append(" => ");
        if (value instanceof String) {
            b.append("\"").append(value).append("\"");
        } else {
            b.append(value);
        }
        b.append(";");

        return b.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof PropertyOperation)) {
            return false;
        }

        if (!super.equals(o)) {
            return false;
        }

        PropertyOperation that = (PropertyOperation) o;

        return Objects.equals(pid, that.pid) && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pid, value);
    }
}