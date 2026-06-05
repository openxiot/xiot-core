package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.definition.type.AttributeType;
import cn.geekcity.zcl.spec.definition.type.ClusterType;

import java.util.List;

public class ClusterDefinition {

    private ClusterType type;
    private List<AttributeType> requiredAttributes;
    private List<AttributeType> optionalAttributes;

    public ClusterDefinition(ClusterType type, List<AttributeType> requiredAttributes, List<AttributeType> optionalAttributes) {
        this.type = type;
        this.requiredAttributes = requiredAttributes;
        this.optionalAttributes = optionalAttributes;
    }

    public ClusterType type() {
        return type;
    }

    public ClusterDefinition type(ClusterType type) {
        this.type = type;
        return this;
    }

    public List<AttributeType> requiredAttributes() {
        return requiredAttributes;
    }

    public ClusterDefinition requiredAttributes(List<AttributeType> requiredAttributes) {
        this.requiredAttributes = requiredAttributes;
        return this;
    }

    public List<AttributeType> optionalAttributes() {
        return optionalAttributes;
    }

    public ClusterDefinition optionalAttributes(List<AttributeType> optionalAttributes) {
        this.optionalAttributes = optionalAttributes;
        return this;
    }
}
