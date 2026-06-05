package cn.geekcity.xiot.spec.operation;

import cn.geekcity.xiot.spec.status.Status;
import cn.geekcity.xiot.spec.xid.ActionID;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author ouyang
 */
public class ActionOperation extends AbstractOperation {

    private ActionID aid;
    private String oid;
    private final Map<Integer, ArgumentOperation> in = new HashMap<>();
    private final Map<Integer, ArgumentOperation> out = new HashMap<>();
    private boolean argumentsCompact = false;

    public ActionOperation() {
    }

    public ActionOperation(ActionOperation other) {
        this.aid = new ActionID(other.aid().did(), other.siid(), other.iid());
        this.oid = other.oid;

        for (Map.Entry<Integer, ArgumentOperation> e : other.in.entrySet()) {
            int iid = e.getKey();
            ArgumentOperation argument = e.getValue();
            in.put(iid, new ArgumentOperation(argument));
        }
    }

    public ActionOperation(String did, int siid, int piid) {
        this.aid = new ActionID(did, siid, piid);
    }

    public ActionOperation(ActionID aid) {
        this.aid = aid;
    }

    public ActionOperation(ActionID aid, String oid, Collection<ArgumentOperation> in) {
        this.aid = aid;
        this.oid = oid;
        this.in(in);

        if (this.aid.invalid()) {
            this.status(Status.AID_INVALID);
        }
    }

    public ActionOperation(ActionID aid, Collection<ArgumentOperation> out) {
        this.aid = aid;
        this.out(out);

        if (this.aid.invalid()) {
            this.status(Status.AID_INVALID);
        }
    }

    public ActionOperation(int status, String description) {
        super(status, description);
    }

    public ActionOperation did(String did) {
        this.aid.did(did);
        return this;
    }

    public ActionOperation error(int status, String description) {
        this.status(status);
        this.description(description);
        return this;
    }

    @Override
    public String did() {
        return aid.did();
    }

    @Override
    public int siid() {
        return aid.siid();
    }

    @Override
    public int iid() {
        return aid.iid();
    }

    public ActionID aid() {
        return aid;
    }

    public String oid() {
        return oid;
    }

    public ActionOperation oid(String oid) {
        this.oid = oid;
        return this;
    }

    public Map<Integer, ArgumentOperation> in() {
        return in;
    }

    public ActionOperation in(Collection<ArgumentOperation> arguments) {
        for (ArgumentOperation a : arguments) {
            this.in.put(a.piid(), a);
        }

        return this;
    }

    public Map<Integer, ArgumentOperation> out() {
        return out;
    }

    public ActionOperation out(Collection<ArgumentOperation> arguments) {
        for (ArgumentOperation a : arguments) {
            this.out.put(a.piid(), a);
        }

        return this;
    }

    public boolean argumentsCompact() {
        return argumentsCompact;
    }

    public ActionOperation argumentsCompact(boolean argumentsCompact) {
        this.argumentsCompact = argumentsCompact;
        return this;
    }

    @Override
    public String toString(boolean pretty, boolean tab) {
        StringBuilder b = new StringBuilder();

        if (tab) {
            b.append("    ");
        }

        b.append(aid.toString());
        if (in.size() > 0) {
            b.append(" =>");

            if (!pretty) {
                b.append(" ");
            }

            b.append(ArgumentOperation.toString(in, pretty, tab));
        }
        b.append(";");

        return b.toString();
    }

    @Override
    public String toString() {
        return toString(true, false);
    }

    @Override
    public int hashCode() {
        return Objects.hash(aid.toString());
    }
}