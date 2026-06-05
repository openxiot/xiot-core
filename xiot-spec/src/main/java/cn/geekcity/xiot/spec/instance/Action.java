package cn.geekcity.xiot.spec.instance;

import cn.geekcity.xiot.spec.definition.urn.ActionType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class Action implements Comparable<Action> {

    private int iid;
    private ActionType type;
    private Map<String, String> description = new HashMap<>();
    private final Map<Integer, Argument> in = new HashMap<>();
    private final Map<Integer, Argument> out = new HashMap<>();

    public Action() {
    }

    public Action(int iid, ActionType type) {
        this.iid = iid;
        this.type = type;
    }

    public Action(
            int iid,
            ActionType type,
            Map<String, String> description,
            Collection<Argument> in,
            Collection<Argument> out
    ) {
        this.iid = iid;
        this.type = type;

        if (description != null) {
            this.description = description;
        }

        this.in(in);
        this.out(out);
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        if (description != null) {
            this.description = description;
        }
    }

    public int iid() {
        return iid;
    }

    public void iid(int iid) {
        this.iid = iid;
    }

    public Map<Integer, Argument> in() {
        return in;
    }

    public void in(Collection<Argument> in) {
        for (Argument a : in) {
            this.in.put(a.piid(), a);
        }
    }

    public Map<Integer, Argument> out() {
        return out;
    }

    public void out(Collection<Argument> out) {
        for (Argument a : out) {
            this.out.put(a.piid(), a);
        }
    }

    public ActionType type() {
        return type;
    }

    public void type(ActionType type) {
        this.type = type;
    }

    @Override
    public int compareTo(Action o) {
        return this.iid - o.iid;
    }
}