package cn.geekcity.xiot.spec.template;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class ServiceTemplate {

    private boolean required;
    private int iid;
    private ServiceType type;
    private Map<String, String> description = new HashMap<>();
    private final Map<Integer, PropertyTemplate<?>> properties = new HashMap<>();
    private final Map<Integer, ActionTemplate> actions = new HashMap<>();
    private final Map<Integer, EventTemplate> events = new HashMap<>();
    private boolean propertyAddable = false;
    private boolean actionAddable = false;
    private boolean eventAddable = false;

    public ServiceTemplate() {
    }

    public ServiceTemplate(String type) {
        this.type = ServiceType.parse(type);
    }

    public ServiceTemplate(boolean required,
                           int iid,
                           ServiceType type,
                           Map<String, String> description,
                           List<PropertyTemplate<Object>> properties,
                           List<ActionTemplate> actions,
                           List<EventTemplate> events,
                           boolean propertyAddable,
                           boolean actionAddable,
                           boolean eventAddable) {
        this.required = required;
        this.iid = iid;
        this.type = type;
        this.description = description;
        this.propertyAddable = propertyAddable;
        this.actionAddable = actionAddable;
        this.eventAddable = eventAddable;

        for (PropertyTemplate<?> property : properties) {
            this.properties.put(property.iid(), property);
        }

        for (ActionTemplate action : actions) {
            this.actions.put(action.iid(), action);
        }

        for (EventTemplate event : events) {
            this.events.put(event.iid(), event);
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

    public ServiceType type() {
        return type;
    }

    public void type(ServiceType type) {
        this.type = type;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }

    public Map<Integer, PropertyTemplate<?>> properties() {
        return properties;
    }

    public Map<Integer, ActionTemplate> actions() {
        return actions;
    }

    public Map<Integer, EventTemplate> events() {
        return events;
    }

    public boolean propertyAddable() {
        return propertyAddable;
    }

    public void propertyAddable(boolean propertyAddable) {
        this.propertyAddable = propertyAddable;
    }

    public boolean actionAddable() {
        return actionAddable;
    }

    public void actionAddable(boolean actionAddable) {
        this.actionAddable = actionAddable;
    }

    public boolean eventAddable() {
        return eventAddable;
    }

    public void eventAddable(boolean eventAddable) {
        this.eventAddable = eventAddable;
    }
}