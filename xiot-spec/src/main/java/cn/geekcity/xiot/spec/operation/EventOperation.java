package cn.geekcity.xiot.spec.operation;

import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.EventID;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * @author ouyang
 */
public class EventOperation extends AbstractOperation {

    private final EventID eid;
    private String oid;
    private final Map<Integer, ArgumentOperation> arguments = new HashMap<>();
    private boolean argumentsCompact = false;

    public EventOperation(String eid) {
        this(new EventID(eid));
    }

    public EventOperation(EventID eid) {
        this.eid = eid;
        if (this.eid.invalid()) {
            this.status(Status.AID_INVALID);
        }
    }

    public EventOperation(String did, int siid, int eiid) {
        this(new EventID(did, siid, eiid));
    }

    public EventOperation(String did, int siid, int eiid, Collection<ArgumentOperation> arguments) {
        this(new EventID(did, siid, eiid));
        this.arguments(arguments);
    }

    public EventOperation(EventID eid, Collection<ArgumentOperation> arguments) {
        this.eid = eid;
        this.arguments(arguments);

        if (this.eid.invalid()) {
            this.status(Status.AID_INVALID);
        }
    }

    public EventID eid() {
        return eid;
    }

    public String oid() {
        return oid;
    }

    public EventOperation oid(String oid) {
        this.oid = oid;
        return this;
    }

    public Map<Integer, ArgumentOperation> arguments() {
        return arguments;
    }

    public EventOperation arguments(Collection<ArgumentOperation> list) {
        if (list != null) {
            for (ArgumentOperation a : list) {
                this.arguments.put(a.piid(), a);
            }
        }

        return this;
    }

    @Override
    public String did() {
        return eid.did();
    }

    @Override
    public int siid() {
        return eid.siid();
    }

    @Override
    public int iid() {
        return eid.iid();
    }

    public boolean argumentsCompact() {
        return argumentsCompact;
    }

    public EventOperation argumentsCompact(boolean argumentsCompact) {
        this.argumentsCompact = argumentsCompact;
        return this;
    }

    @Override
    public String toString(boolean pretty, boolean tab) {
        StringBuilder b = new StringBuilder();

        if (tab) {
            b.append("    ");
        }

        b.append(eid.toString());
        b.append(" =>");

        if (! pretty) {
            b.append(" ");
        }

        b.append(ArgumentOperation.toString(arguments, pretty, tab));
        b.append(";");

        return b.toString();
    }

    @Override
    public String toString() {
        return toString(false, false);
    }
}
