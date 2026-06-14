package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class EventDefinition extends WithLifecycle {

    private EventType type;
    private Map<String, String> description = new HashMap<>();
    private final List<ArgumentDefinition> arguments = new ArrayList<>();

    public EventDefinition(EventType type) {
        this.type = type;
    }

    public EventDefinition(EventType type, Map<String, String> description, List<ArgumentDefinition> arguments) {
        this.type = type;
        this.description = description;
        this.arguments.addAll(arguments);
    }

    public EventType type() {
        return type;
    }

    public void type(EventType type) {
        this.type = type;
    }

    public List<ArgumentDefinition> arguments() {
        return arguments;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }
}