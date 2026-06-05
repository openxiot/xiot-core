package cn.geekcity.xiot.spec.definition.property;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Map;

public class ValueDefinition<T> {

    private DataValue<T> value;
    private Map<String, String> description;

    public ValueDefinition() {
    }

    public ValueDefinition(DataValue<T> value, Map<String, String> description) {
        this.value = value;
        this.description = description;
    }

    public ValueDefinition(DataFormat format, Object value, Map<String, String> description) {
        this.description = description;
        this.value = format.createValue(value);
        if (this.value == null) {
            throw new IllegalArgumentException("value invalid");
        }
    }

    public DataValue<T> value() {
        return value;
    }

    public void setValue(DataValue<T> value) {
        this.value = value;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }
}
