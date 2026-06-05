package cn.geekcity.xiot.spec.definition.property;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.List;

public class ValueList<T> implements ConstraintValue<T> {

    private final List<ValueDefinition<T>> values;

    public ValueList(List<ValueDefinition<T>> values) {
        this.values = values;
    }

    @Override
    public boolean validate(DataValue<T> value) {
        for (ValueDefinition<T> v : values) {
            if (v.value().equals(value)) {
                return true;
            }
        }

        return false;
    }

    public List<ValueDefinition<T>> values() {
        return values;
    }
}