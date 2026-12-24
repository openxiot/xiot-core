package cn.geekcity.xiot.spec.definition.property;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap8;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap16;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmap32;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmask8;
import cn.geekcity.xiot.spec.definition.property.data.value.Vbitmask16;

import java.util.List;

public class ValueList<T> implements ConstraintValue<T> {

    private final List<ValueDefinition<T>> values;

    public ValueList(List<ValueDefinition<T>> values) {
        this.values = values;
    }

    @Override
    public boolean validate(DataValue<T> value) {
        if (isBitmap(value)) {
            long raw = bitmapValue(value);
            long defined = 0;
            for (ValueDefinition<T> v : values) {
                if (v.value() != null && v.value().rawValue() instanceof Number) {
                    long bit = ((Number) v.value().rawValue()).longValue();
                    if (bit >= 0 && bit < 64) {
                        defined |= (1L << bit);
                    }
                }
            }
            return (raw & ~defined) == 0;
        }

        for (ValueDefinition<T> v : values) {
            if (v.value().equals(value)) {
                return true;
            }
        }

        return false;
    }

    private boolean isBitmap(DataValue<T> value) {
        return value instanceof Vbitmap8 || value instanceof Vbitmap16 || value instanceof Vbitmap32
                || value instanceof Vbitmask8 || value instanceof Vbitmask16;
    }

    private long bitmapValue(DataValue<T> value) {
        if (value instanceof Vbitmap8) {
            return ((Vbitmap8) value).rawValue();
        }

        if (value instanceof Vbitmap16) {
            return ((Vbitmap16) value).rawValue();
        }

        if (value instanceof Vbitmask8) {
            return ((Vbitmask8) value).rawValue();
        }

        if (value instanceof Vbitmask16) {
            return ((Vbitmask16) value).rawValue();
        }

        return ((Vbitmap32) value).rawValue();
    }

    public List<ValueDefinition<T>> values() {
        return values;
    }
}