package cn.geekcity.zcl.spec.definition.attribute;

import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;

import java.util.List;

public class ValueList implements ConstraintValue {

    private final List<ValueDefinition> values;

    public ValueList(List<ValueDefinition> values) {
        this.values = values;
    }

    @Override
    public boolean validate(DataValue value) {
        for (ValueDefinition v : values) {
            if (v.value().equals(value)) {
                return true;
            }
        }

        return false;
    }

    public List<ValueDefinition> values() {
        return values;
    }
}