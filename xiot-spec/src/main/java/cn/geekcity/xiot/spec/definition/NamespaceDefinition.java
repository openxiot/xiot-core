package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.visibility.Visibility;

import java.util.HashMap;
import java.util.Map;

/**
 * @author ouyang
 */
public class NamespaceDefinition {

    private String namespace;
    private Map<String, String> description = new HashMap<>();
    private Visibility visibility = Visibility.UNDEFINED;
    private String organization;

    public NamespaceDefinition(String namespace) {
        this.namespace = namespace;
    }

    public NamespaceDefinition(String namespace, Map<String, String> description) {
        this.namespace = namespace;
        this.description = description;
    }

    public String namespace() {
        return namespace;
    }

    public NamespaceDefinition namespace(String namespace) {
        this.namespace = namespace;
        return this;
    }

    public Map<String, String> description() {
        return description;
    }

    public NamespaceDefinition description(Map<String, String> description) {
        this.description = description;
        return this;
    }

    public Visibility visibility() {
        return visibility;
    }

    public NamespaceDefinition visibility(Visibility visibility) {
        this.visibility = visibility;
        return this;
    }

    public NamespaceDefinition visibility(String visibility) {
        return visibility(Visibility.of(visibility));
    }

    public String organization() {
        return organization;
    }

    public NamespaceDefinition organization(String organization) {
        this.organization = organization;
        return this;
    }
}