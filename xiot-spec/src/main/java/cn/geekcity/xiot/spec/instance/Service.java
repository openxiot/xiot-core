package cn.geekcity.xiot.spec.instance;

import cn.geekcity.xiot.spec.definition.urn.ServiceType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Service implements Comparable<Service> {

    protected int iid;
    protected ServiceType type;
    protected Map<String, String> description = new HashMap<>();
    protected final Map<Integer, Property<?>> properties = new HashMap<>();
    protected final Map<Integer, Action> actions = new HashMap<>();
    protected final Map<Integer, Event> events = new HashMap<>();

    public Service() {
    }

    public Service(String type) {
        this.type = ServiceType.parse(type);
    }

    public Service(int iid, ServiceType type) {
        this.iid = iid;
        this.type = type;
    }

    public Service(
            int iid,
            ServiceType type,
            Map<String, String> description,
            List<Property<Object>> properties,
            List<Action> actions,
            List<Event> events
    ) {
        this(iid, type);

        if (description != null) {
            this.description = description;
        }

        this.properties(properties);
        this.actions(actions);
        this.events(events);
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

    public ServiceType type() {
        return type;
    }

    public void type(ServiceType type) {
        this.type = type;
    }

    public Map<Integer, Property<?>> properties() {
        return properties;
    }

    public void properties(List<Property<Object>> properties) {
        for (Property<?> p : properties) {
            this.properties.put(p.iid(), p);
        }
    }

    public Map<Integer, Action> actions() {
        return actions;
    }

    public void actions(List<Action> actions) {
        for (Action a : actions) {
            this.actions.put(a.iid(), a);
        }
    }

    public Map<Integer, Event> events() {
        return events;
    }

    public void events(List<Event> events) {
        for (Event e : events) {
            this.events.put(e.iid(), e);
        }
    }

    @Override
    public int compareTo(Service o) {
        return this.iid - o.iid;
    }
}