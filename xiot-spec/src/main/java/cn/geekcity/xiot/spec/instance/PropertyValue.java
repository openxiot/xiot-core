package cn.geekcity.xiot.spec.instance;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;

public class PropertyValue<T> {

    public static <T> PropertyValue<T> create(DataFormat format) {
        PropertyValue<T> value = new PropertyValue<>();
        value.format = format;
        value.initValue = format.createDefaultValue();
        return value;
    }

    private DataFormat format;
    private DataValue<T> initValue = null;
    private volatile DataValue<T> currentValue = null;
    private volatile DataValue<T> defaultValue = null;

    private PropertyValue() {
    }

    public void update(DataValue<T> value) throws IllegalArgumentException {
        if (value == null) {
            throw new IllegalArgumentException("DataValue is null");
        }

        if (! format.check(value)) {
            throw new IllegalArgumentException(String.format("DataFormat is: %s, Illegal Value: %s", format.toString(), value.getClass().getSimpleName()));
        }

        this.currentValue = value;
    }

    public DataValue<T> value() {
        if (this.currentValue != null) {
            return this.currentValue;
        }

        if (this.defaultValue != null) {
            return this.defaultValue;
        }

        return this.initValue;
    }

    public DataValue<T> defaultValue() {
        return defaultValue;
    }

    public void defaultValue(DataValue<T> v) {
        this.defaultValue = v;
    }
}