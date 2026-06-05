package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.urn.UnitType;

import java.util.HashMap;
import java.util.Map;

/**
 * only for console
 * @author ouyang
 */
public class UnitDefinition {

    private final UnitType type;
    private Map<String, String> description = new HashMap<>();

    public UnitDefinition(UnitType type) {
        this.type = type;
    }

    public UnitDefinition(UnitType type, Map<String, String> description) {
        this.type = type;
        this.description = description;
    }

    public UnitType type() {
        return type;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }
}