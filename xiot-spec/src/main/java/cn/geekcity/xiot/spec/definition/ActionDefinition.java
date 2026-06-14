package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class ActionDefinition extends WithLifecycle {

    private ActionType type;
    private Map<String, String> description = new HashMap<>();
    private final List<ArgumentDefinition> in = new ArrayList<>();
    private final List<ArgumentDefinition> out = new ArrayList<>();

    public ActionDefinition(ActionType type) {
        this.type = type;
    }

    public ActionDefinition(ActionType type, Map<String, String> description, List<ArgumentDefinition> in, List<ArgumentDefinition> out) {
        this.type = type;
        this.description = description;

        if (in != null) {
            this.in.addAll(in);
        }

        if (out != null) {
            this.out.addAll(out);
        }
    }

    public ActionType type() {
        return type;
    }

    public void type(ActionType type) {
        this.type = type;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }

    public List<ArgumentDefinition> in() {
        return in;
    }

    public List<ArgumentDefinition> out() {
        return out;
    }
}