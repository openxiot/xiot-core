package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.urn.ActionType;
import cn.geekcity.xiot.spec.definition.urn.EventType;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.definition.urn.ServiceType;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class ServiceDefinition extends WithLifecycle {

    private ServiceType type;
    private Map<String, String> description = new HashMap<>();
    private final List<PropertyType> requiredProperties = new ArrayList<>();
    private final List<PropertyType> optionalProperties = new ArrayList<>();
    private final List<ActionType> requiredActions = new ArrayList<>();
    private final List<ActionType> optionalActions = new ArrayList<>();
    private final List<EventType> requiredEvents = new ArrayList<>();
    private final List<EventType> optionalEvents = new ArrayList<>();

    public ServiceDefinition(ServiceType type) {
        this.type = type;
    }

    public ServiceDefinition(ServiceType type,
                             Map<String, String> description,
                             List<PropertyType> requiredProperties,
                             List<PropertyType> optionalProperties,
                             List<ActionType> requiredActions,
                             List<ActionType> optionalActions,
                             List<EventType> requiredEvents,
                             List<EventType> optionalEvents) {
        this.type = type;
        this.description = description;

        if (requiredProperties != null) {
            this.requiredProperties.addAll(requiredProperties);
        }

        if (optionalProperties != null) {
            this.optionalProperties.addAll(optionalProperties);
        }

        if (requiredActions != null) {
            this.requiredActions.addAll(requiredActions);
        }

        if (optionalActions != null) {
            this.optionalActions.addAll(optionalActions);
        }

        if (requiredEvents != null) {
            this.requiredEvents.addAll(requiredEvents);
        }

        if (optionalEvents != null) {
            this.optionalEvents.addAll(optionalEvents);
        }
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

    public List<PropertyType> requiredProperties() {
        return requiredProperties;
    }

    public List<PropertyType> optionalProperties() {
        return optionalProperties;
    }

    public List<ActionType> requiredActions() {
        return requiredActions;
    }

    public List<ActionType> optionalActions() {
        return optionalActions;
    }

    public List<EventType> requiredEvents() {
        return requiredEvents;
    }

    public List<EventType> optionalEvents() {
        return optionalEvents;
    }
}