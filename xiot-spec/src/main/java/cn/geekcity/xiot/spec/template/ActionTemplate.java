package cn.geekcity.xiot.spec.template;

import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.instance.Argument;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class ActionTemplate {

    private boolean required;
    private int iid;
    private ActionType type;
    private Map<String, String> description = new HashMap<>();
    private final Map<Integer, Argument> in = new HashMap<>();
    private final Map<Integer, Argument> out = new HashMap<>();

    public ActionTemplate() {
    }

    public ActionTemplate(String type) {
        this.type = ActionType.parse(type);
    }

    public ActionTemplate(int iid, ActionType type) {
        this.type = type;
    }

    public ActionTemplate(boolean required, int iid, ActionType type, Map<String, String> description, List<Argument> in, List<Argument> out) {
        this.required = required;
        this.iid = iid;
        this.description = description;
        this.type = type;

        for (Argument argument : in) {
            this.in.put(argument.piid(), argument);
        }

        for (Argument argument : out) {
            this.out.put(argument.piid(), argument);
        }
    }

    public int iid() {
        return iid;
    }

    public void iid(int iid) {
        this.iid = iid;
    }

    public boolean required() {
        return required;
    }

    public void required(boolean required) {
        this.required = required;
    }

    public boolean optional() {
        return !required;
    }

    public void optional(boolean optional) {
        this.required = !optional;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }

    public Map<Integer, Argument> in() {
        return in;
    }

    public Map<Integer, Argument> out() {
        return out;
    }

    public ActionType type() {
        return type;
    }

    public void type(ActionType type) {
        this.type = type;
    }
}