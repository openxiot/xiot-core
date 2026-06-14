package cn.geekcity.xiot.spec.template;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class DeviceTemplate extends WithLifecycle {

    private DeviceType type;
    private Map<String, String> description = new HashMap<>();
    private final Map<Integer, ServiceTemplate> services = new HashMap<>();

    public DeviceTemplate() {
    }

    public DeviceTemplate(DeviceType type, Map<String, String> description) {
        this.type = type;
        this.description = description;
    }

    public DeviceTemplate(DeviceType type, Map<String, String> description, List<ServiceTemplate> services) {
        this.type = type;
        this.description = description;

        for (ServiceTemplate service : services) {
            this.services.put(service.iid(), service);
        }
    }

    public void type(DeviceType type) {
        this.type = type;
    }

    public DeviceType type() {
        return type;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }

    public Map<Integer, ServiceTemplate> services() {
        return this.services;
    }
}