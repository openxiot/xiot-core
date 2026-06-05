package cn.geekcity.xiot.spec.definition;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ouyang
 */
public class CategoryDefinition {

    private String name;
    private Map<String, String> description = new HashMap<>();

    public CategoryDefinition(String name) {
        this.name = name;
    }

    public CategoryDefinition(String name, Map<String, String> description) {
        this.name = name;
        this.description = description;
    }

    public String name() {
        return name;
    }

    public CategoryDefinition name(String name) {
        this.name = name;
        return this;
    }

    public Map<String, String> description() {
        return description;
    }

    public CategoryDefinition description(Map<String, String> description) {
        this.description = description;
        return this;
    }
}