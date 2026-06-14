package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.urn.FormatType;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.HashMap;
import java.util.Map;

/**
 * only for console
 * @author ouyang
 */
public class FormatDefinition extends WithLifecycle {

    private final FormatType type;
    private Map<String, String> description = new HashMap<>();

    public FormatDefinition(FormatType type) {
        this.type = type;
    }

    public FormatDefinition(FormatType type, Map<String, String> description) {
        this.type = type;
        this.description = description;
    }

    public FormatType type() {
        return type;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }
}