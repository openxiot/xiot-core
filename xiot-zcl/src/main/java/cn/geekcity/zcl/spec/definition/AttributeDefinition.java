package cn.geekcity.zcl.spec.definition;

import cn.geekcity.zcl.spec.definition.attribute.Access;
import cn.geekcity.zcl.spec.definition.attribute.BitDefinition;
import cn.geekcity.zcl.spec.definition.attribute.ConstraintValue;
import cn.geekcity.zcl.spec.definition.attribute.Length;
import cn.geekcity.zcl.spec.definition.attribute.data.DataFormat;
import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;
import cn.geekcity.zcl.spec.definition.type.AttributeType;

import java.util.ArrayList;
import java.util.List;

public class AttributeDefinition {

    private AttributeType type;
    private DataFormat format = DataFormat.UNKNOWN;
    private Access access = new Access();
    private Length length = null;
    private List<BitDefinition> bits = new ArrayList<>();
    private ConstraintValue constraintValue;
    private Object defaultValue;

    public AttributeType type() {
        return type;
    }

    public AttributeDefinition type(AttributeType type) {
        this.type = type;
        return this;
    }

    public DataFormat format() {
        return format;
    }

    public AttributeDefinition format(DataFormat format) {
        this.format = format;
        return this;
    }

    public Access access() {
        return access;
    }

    public AttributeDefinition access(Access access) {
        this.access = access;
        return this;
    }

    public Length length() {
        return length;
    }

    public AttributeDefinition length(Length length) {
        this.length = length;
        return this;
    }

    public List<BitDefinition> bits() {
        return bits;
    }

    public AttributeDefinition bits(List<BitDefinition> bits) {
        this.bits = bits;
        return this;
    }

    public ConstraintValue constraintValue() {
        return constraintValue;
    }

    public AttributeDefinition constraintValue(ConstraintValue constraintValue) {
        this.constraintValue = constraintValue;
        return this;
    }

    public Object defaultValue() {
        return defaultValue;
    }

    public AttributeDefinition defaultValue(Object defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    public boolean validate(DataValue value) {
        if (value == null) {
            System.out.println("attribute value validate failed, value is null");
            return false;
        }

        if (!this.format.getJavaClass().isInstance(value)) {
            System.out.println("attribute value validate failed, expect format: " + this.format.getJavaClass().getSimpleName()
                    + " but value.format: " + value.getClass().getSimpleName());
            return false;
        }

        return constraintValue == null || constraintValue.validate(value);
    }
}
