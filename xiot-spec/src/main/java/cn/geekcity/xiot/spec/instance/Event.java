package cn.geekcity.xiot.spec.instance;

import cn.geekcity.xiot.spec.definition.urn.EventType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class Event implements Comparable<Event> {

    private int iid;
    private EventType type;
    private Map<String, String> description = new HashMap<>();
    private final Map<Integer, Argument> arguments = new HashMap<>();

    public Event() {
    }

    public Event(int iid, EventType type) {
        this.iid = iid;
        this.type = type;
    }

    public Event(int iid, EventType type, Map<String, String> description, Collection<Argument> arguments) {
        this.iid = iid;
        this.type = type;

        if (description != null) {
            this.description = description;
        }

        this.arguments(arguments);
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

    public void iid(int instanceID) {
        this.iid = instanceID;
    }

    public Map<Integer, Argument> arguments() {
        return arguments;
    }

    public void arguments(Collection<Argument> arguments) {
        for (Argument a : arguments) {
            this.arguments.put(a.piid(), a);
        }
    }

    public EventType type() {
        return type;
    }

    public void type(EventType type) {
        this.type = type;
    }

    @Override
    public int compareTo(Event o) {
        return this.iid - o.iid;
    }
}