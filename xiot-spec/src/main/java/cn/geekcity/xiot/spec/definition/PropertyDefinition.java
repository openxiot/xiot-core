package cn.geekcity.xiot.spec.definition;

import cn.geekcity.xiot.spec.definition.property.Access;
import cn.geekcity.xiot.spec.definition.property.ConstraintValue;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.lifecycle.WithLifecycle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public class PropertyDefinition<T> extends WithLifecycle {

    private PropertyType type;
    private Map<String, String> description = new HashMap<>();
    private DataFormat format = DataFormat.UNKNOWN;
    private Access access = new Access();
    private ConstraintValue<T> constraintValue;
    private String unit;
    private Number scale;
    private List<PropertyType> members = new ArrayList<>();
    private ElementDefinition element;

    public PropertyDefinition() {
    }

    public PropertyDefinition(PropertyType type) {
        this.type = type;
    }

    public PropertyDefinition(PropertyType type, Map<String, String> description, Access access, DataFormat format, ConstraintValue<T> value) {
        this(type, description, access, format, value, null);
    }

    public PropertyDefinition(PropertyType type, Map<String, String> description, Access access, DataFormat format, ConstraintValue<T> value, String unit) {
        this.type = type;
        this.description = description;
        this.access = access;
        this.format = format;
        this.constraintValue = value;
        this.unit = unit;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        this.description = description;
    }

    public Access access() {
        return access;
    }

    public void access(Access access) {
        this.access = access;
    }

    public boolean readable() {
        return access.isReadable();
    }

    public void readable(boolean readable) {
        access.setReadable(readable);
    }

    public boolean writable() {
        return access.isWritable();
    }

    public void writable(boolean writable) {
        access.setWritable(writable);
    }

    public boolean notifiable() {
        return access.isNotifiable();
    }

    public void notifiable(boolean notifiable) {
        access.setNotifiable(notifiable);
    }

    public boolean argument() {
        return access.isArgument();
    }

    public void argument(boolean argument) {
        access.setArgument(argument);
    }

    public boolean scene() {
        return access.isScene();
    }

    public void scene(boolean scene) {
        access.setScene(scene);
    }

    public boolean timedWrite() {
        return access.isTimedWrite();
    }

    public void timedWrite(boolean timedWrite) {
        access.setTimedWrite(timedWrite);
    }

    public PropertyType type() {
        return type;
    }

    public void type(PropertyType type) {
        this.type = type;
    }

    public DataFormat format() {
        return format;
    }

    public void format(DataFormat format) {
        this.format = format;
    }

    public String unit() {
        return unit;
    }

    public void unit(String unit) {
        this.unit = unit;
    }

    public Number scale() {
        return scale;
    }

    public void scale(Number scale) {
        this.scale = scale;
    }

    public List<PropertyType> members() {
        return members;
    }

    public void members(List<PropertyType> members) {
        this.members = members;
    }

    public void element(ElementDefinition element) {
        this.element = element;
    }

    public ElementDefinition element() {
        return element;
    }

    public ConstraintValue<T> constraintValue() {
        return constraintValue;
    }

    public void constraintValue(ConstraintValue<T> constraintValue) {
        this.constraintValue = constraintValue;
    }

    public boolean validate(DataValue<T> value) {
        if (value == null) {
            System.out.println("property value validate failed, value is null");
            return false;
        }

        if (!this.format.getJavaClass().isInstance(value)) {
            System.out.println("property value validate failed, expect format: " + this.format.getJavaClass().getSimpleName()
            + " but value.format: " + value.getClass().getSimpleName());
            return false;
        }

        return constraintValue == null || constraintValue.validate(value);
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((type == null) ? 0 : type.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null) {
            return false;
        }

        if (getClass() != obj.getClass()) {
            return false;
        }

        PropertyDefinition<?> other = (PropertyDefinition<?>) obj;
        if (type == null) {
            return other.type == null;
        } else {
            return type.equals(other.type);
        }
    }
}