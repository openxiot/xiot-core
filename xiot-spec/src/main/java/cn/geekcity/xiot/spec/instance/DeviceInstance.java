package cn.geekcity.xiot.spec.instance;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeviceInstance extends WithLifecycle {

    private Urn type;
    private Map<String, String> description = new HashMap<>();
    private final Map<Integer, Service> services = new HashMap<>();

    public DeviceInstance() {
    }

    public DeviceInstance(Urn type) {
        this(type, null, null);
    }

    public DeviceInstance(Urn type, Map<String, String> description, List<Service> services) {
        this.type = type;

        if (description != null) {
            this.description = description;
        }

        if (services != null) {
            for (Service service : services) {
                this.services.put(service.iid(), service);
            }
        }
    }

    public void type(Urn type) {
        this.type = type;
    }

    public Urn type() {
        return type;
    }

    public Map<Integer, Service> services() {
        return this.services;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }
}