package cn.geekcity.xiot.spec.template;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.HashMap;
import java.util.Map;

public class TemplateSummary extends WithLifecycle {

    private DeviceType type;
    private Map<String, String> description = new HashMap<>();

    public TemplateSummary() {
    }

    public TemplateSummary(DeviceType type, Map<String, String> description) {
        this.type = type;
        this.description = description;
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
}