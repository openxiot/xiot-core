package cn.geekcity.zcl.spec.definition.attribute;

import cn.geekcity.zcl.spec.definition.attribute.data.DataFormat;
import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;

import java.util.Map;

public class ValueDefinition {

    private DataValue value;
    private Map<String, String> description;

    public ValueDefinition() {
    }

    public ValueDefinition(DataValue value, Map<String, String> description) {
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

    public DataValue value() {
        return value;
    }

    public void setValue(DataValue value) {
        this.value = value;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }
}
