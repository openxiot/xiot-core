package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ouyang
 */
public class DeviceDefinition extends WithLifecycle {

    private final String category;
    private final DeviceType type;
    private Map<String, String> description = new HashMap<>();

    public DeviceDefinition(String category, DeviceType type) {
        this.category = category;
        this.type = type;
    }

    public DeviceDefinition(String category, DeviceType type, Map<String, String> description) {
        this.category = category;
        this.type = type;
        this.description = description;
    }

    public String category() {
        return category;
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