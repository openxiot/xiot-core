package cn.geekcity.xiot.spec.image;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.property.data.value.Vcombination;
import cn.geekcity.xiot.spec.instance.Property;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import cn.geekcity.xiot.spec.status.Status;

import java.util.Map;

public class PropertyImage<T> extends Property<T> {

    private PropertyOperation lastOperation;

    public PropertyImage() {
        super();
    }

    public PropertyImage(Property<T> property) {
        this.iid(property.iid());
        this.type(property.type());
        this.description(property.description());
        this.format(property.format());
        this.access(property.access());
        this.constraintValue(property.constraintValue());
        this.unit(property.unit());
        this.members(property.members());
        super.initializeValue();
    }

    public void tryRead(PropertyOperation o) {
        if (super.readable()) {
            o.value(super.currentValue().rawValue());
        } else {
            o.status(Status.PROPERTY_CANNOT_READ);
            o.description("property cannot read");
        }
    }

    public void checkValue(PropertyOperation o) {
        if (super.trySetValue(o.value())) {
            o.status(Status.COMPLETED);
        } else {
            o.status(Status.PROPERTY_VALUE_INVALID);
            o.description("property value invalid: " + o.value());
        }
    }

    public void tryWrite(PropertyOperation o, boolean save, Map<Integer, Property<?>> properties) {
        if (DataFormat.COMBINATION.equals(format())) {
            tryWriteByCombinationValue(o, save, properties);
        } else {
            tryWrite(o, save);
        }
    }

    private void tryWriteByCombinationValue(PropertyOperation o, boolean save, Map<Integer, Property<?>> properties) {
        if (o.value() instanceof Vcombination) {
            Vcombination combinationValue = (Vcombination) o.value();

            o.status(Status.COMPLETED);

            for (Integer piid : members()) {
                Object value = combinationValue.getValue(piid);

                if (value == null) {
                    o.status(Status.PROPERTY_VALUE_INVALID);
                    o.description(String.format("member value is null: piid: [%s]", piid));
                    break;
                }

                PropertyImage<?> property = (PropertyImage<?>) properties.get(piid);
                PropertyOperation fakeOperation = new PropertyOperation("", 0, piid, value);
                property.tryWriteIgnoreWritable(fakeOperation, save);

                if (fakeOperation.isError()) {
                    o.status(Status.PROPERTY_VALUE_INVALID);
                    o.description(String.format("member value invalid: piid: [%s], value: [%s]", piid, value));
                    break;
                }
            }
        } else {
            o.status(Status.PROPERTY_VALUE_INVALID);
            o.description(String.format("combination value invalid: " + o.value().getClass().getSimpleName()));
        }
    }

    private void tryWrite(PropertyOperation o, boolean save) {
        if (super.writable()) {
            tryWriteIgnoreWritable(o, save);
        } else {
            o.status(Status.PROPERTY_CANNOT_WRITE);
            o.description("property cannot write");
        }
    }

    private void tryWriteIgnoreWritable(PropertyOperation o, boolean save) {
        if (save) {
            update(o);
        } else {
            if (super.trySetValue(o.value())) {
                // 如果o.value的值是浮点型，而property.value是整型，则帮o修正值为整型。
                o.value(format().<DataValue<T>>createValue(o.value()).rawValue());
                o.status(Status.COMPLETED);
            } else {
                o.status(Status.PROPERTY_VALUE_INVALID);
                o.description("property value invalid");
            }
        }
    }

    public void update(PropertyOperation o) {
        this.lastOperation = o;

        if (o.status() == Status.COMPLETED) {
            if (super.setValue(o.value())) {
                // 如果o.value的值是浮点型，而property.value是整型，则帮o修正值为整型。
                o.value(super.currentValue().rawValue());
                o.status(Status.COMPLETED);
            } else {
                o.status(Status.PROPERTY_VALUE_INVALID);
                o.description("value invalid, value: " + o.value() + ", value class: " + o.value().getClass().getSimpleName());
            }
        }
    }

    public void onPropertiesChanged(PropertyOperation o) {
        if (super.notifiable()) {
            this.update(o);
        } else {
            o.status(Status.PROPERTY_CANNOT_NOTIFY);
            o.description("property cannot notify");
        }
    }

    public PropertyOperation lastOperation() {
        return lastOperation;
    }
}