package cn.geekcity.xiot.spec.instance;

import cn.geekcity.xiot.spec.definition.property.Access;
import cn.geekcity.xiot.spec.definition.property.ConstraintValue;
import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.urn.PropertyType;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Property<T> implements Comparable<Property<T>> {

    private int iid;
    private PropertyType type;
    private Map<String, String> description = new HashMap<>();
    private DataFormat format = DataFormat.UNKNOWN;
    private Access access = new Access();
    private ConstraintValue<T> constraintValue;
    private String unit;
    private volatile PropertyValue<T> value;

    // only for combination
    private List<Integer> members = new ArrayList<>();

    // only for array
    private Element element;

    public Property() {
    }

    public Property(int iid) {
        this.iid = iid;
    }

    public Property(int iid, PropertyType type) {
        this.iid = iid;
        this.type = type;
    }

    public Property(int iid, PropertyType type, Access access, DataFormat format) {
        this(iid, type, null, access, format, null, null);
    }

    public Property(int iid, PropertyType type, Map<String, String> description, Access access, DataFormat format, ConstraintValue<T> value) {
        this(iid, type, description, access, format, value, null);
    }

    public Property(int iid, PropertyType type, Map<String, String> description, Access access, DataFormat format, ConstraintValue<T> value, String unit) {
        this.iid = iid;
        this.type = type;

        if (description != null) {
            this.description = description;
        }

        this.access = access;
        this.format = format;
        this.constraintValue = value;
        this.unit = unit;
        initializeValue();
    }

    public void initializeValue() {
        this.value = PropertyValue.create(this.format);
    }

    public int iid() {
        return iid;
    }

    public void iid(int iid) {
        this.iid = iid;
    }

    public Map<String, String> description() {
        return description;
    }

    public void description(Map<String, String> description) {
        if (description != null) {
            this.description = description;
        }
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
        initializeValue();
    }

    public String unit() {
        return unit;
    }

    public void unit(String unit) {
        this.unit = unit;
    }

    public List<Integer> members() {
        return members;
    }

    public void members(List<Integer> members) {
        this.members = members;
    }

    public Element element() {
        return element;
    }

    public void element(Element element) {
        this.element = element;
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
            System.out.println("property value validate failed, respect format: " + this.format.getJavaClass().getSimpleName()
                    + " but value.format: " + value.getClass().getSimpleName());
            return false;
        }

        return constraintValue == null || constraintValue.validate(value);
    }

    public DataValue<T> defaultValue() {
        return this.value.defaultValue();
    }

    public void defaultValue(Object value) {
        if (value != null) {
            DataValue<T> v = this.format.createValue(value);
            if (this.validate(v)) {
                this.value.defaultValue(v);
            } else {
                System.out.println("property default value validate failed, value: " + value);
            }
        }
    }

    public DataValue<T> currentValue() {
        return this.value.value();
    }

    public boolean trySetValues(List<Object> values) {
        for (Object o : values) {
            if (! this.trySetValue(o)) {
                return false;
            }
        }

        return true;
    }

    public boolean trySetValue(Object value) {
        return setDataValue(this.format.<DataValue<T>>createValue(value), false);
    }

    public boolean setValue(Object value) {
        return setDataValue(this.format.<DataValue<T>>createValue(value), true);
    }

    public void setValueForOperation(PropertyOperation o) {
        try {
            setDataValueWithException(this.format.<DataValue<T>>createValue(o.value()), true);
            o.status(Status.COMPLETED);
        } catch (IotError e) {
            o.status(e.status()).description(e.description());
        }
    }

    public boolean setDataValue(DataValue<T> newValue, boolean write) {
        if (newValue == null) {
            System.out.println("setDataValue failed, newValue is null, type: " + type.toString() + ", iid: " + iid);
            return false;
        }

        if (!this.validate(newValue)) {
            return false;
        }

        if (write) {
            value.update(newValue);
        }

        return true;
    }

    private void setDataValueWithException(DataValue<T> newValue, boolean write) throws IotError {
        if (newValue == null) {
            throw new IotError(Status.PROPERTY_VALUE_ERROR, "property value is null");
        }

        if (!this.validate(newValue)) {
            throw new IotError(Status.PROPERTY_VALUE_INVALID, "property value invalid: " + newValue.rawValue());
        }

        if (write) {
            value.update(newValue);
        }
    }

    @Override
    public int compareTo(Property o) {
        return this.iid - o.iid;
    }

    @SuppressWarnings("unchecked")
    public T getValue() {
        if (format() == DataFormat.COMBINATION) {
            if (currentValue().rawValue() instanceof Map<?, ?>) {
                return valueOf((Map<Integer, Object>) currentValue().rawValue());
            } else {
                return null;
            }
        } else {
            return currentValue().rawValue();
        }
    }

    /**
     * 忽略属性是否可写，给属性的成员赋值时，使用此接口给属性赋值。
     * @param value 属性值
     * @throws IotError error
     */
    public void put(T value) throws IotError {
        if (format() == DataFormat.COMBINATION) {
            if (! setValue(toMap(value))) {
                throw IotError.PROPERTY_VALUE_INVALID;
            }
        } else {
            if (! setValue(value)) {
                throw IotError.PROPERTY_VALUE_INVALID;
            }
        }
    }

    /**
     * 忽略属性是否可写，给属性的成员赋值时，使用此接口给属性赋值。
     * @param value 属性值
     * @throws IotError error
     */
    public void putValue(Object value) throws IotError {
        if (! setValue(value)) {
            throw IotError.PROPERTY_VALUE_INVALID;
        }
    }

    /**
     * 构造组合属性值，由具体的组合属性实现，普通属性不需要实现。
     * @param value 组合属性值
     * @return 组合属性值
     */
    protected T valueOf(Map<Integer, Object> value) {
        return null;
    }

    protected Map<Integer, Object> toMap(T value) {
        return new HashMap<>();
    }
}