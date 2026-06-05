package cn.geekcity.xiot.spec.template;

import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.instance.Argument;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class EventTemplate {

    private boolean required;
    private int iid;
    private EventType type;
    private Map<String, String> description = new HashMap<>();
    private final Map<Integer, Argument> arguments = new HashMap<>();

    public EventTemplate() {
    }

    public EventTemplate(String type) {
        this.type = EventType.parse(type);
    }

    public EventTemplate(boolean required, int iid, EventType type, Map<String, String> description, List<Argument> arguments) {
        this.required = required;
        this.iid = iid;
        this.type = type;
        this.description = description;

        for (Argument argument : arguments) {
            this.arguments.put(argument.piid(), argument);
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
        return ! required;
    }

    public void optional(boolean optional) {
        this.required = !optional;
    }

    public Map<Integer, Argument> arguments() {
        return arguments;
    }

    public EventType type() {
        return type;
    }

    public void type(EventType type) {
        this.type = type;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }
}