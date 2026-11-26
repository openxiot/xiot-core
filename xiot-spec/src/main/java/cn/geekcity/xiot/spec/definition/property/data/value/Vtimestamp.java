package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vtimestamp extends DataValue<Long> {

    private final long value;

    public Vtimestamp() {
        value = 0;
    }

    public Vtimestamp(int value) {
        this.value = value;
    }

    public Vtimestamp(long value) {
        this.value = value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vtimestamp v = (Vtimestamp) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vtimestamp min = (Vtimestamp) minValue;
        Vtimestamp max = (Vtimestamp) maxValue;

        return this.value >= min.value && this.value <= max.value;
    }
    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        long minValue = ((Vtimestamp) min).value;
        long maxValue = ((Vtimestamp) max).value;
        long stepValue = ((Vtimestamp) step).value;

        for (long v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Long rawValue() {
        return value;
    }

    public static Vtimestamp valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vtimestamp((Byte) value);
        }

        if (value instanceof Short) {
            return new Vtimestamp((Short) value);
        }

        if (value instanceof Integer) {
            return new Vtimestamp((Integer) value);
        }

        if (value instanceof Long) {
            return new Vtimestamp((Long) value);
        }

        return null;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Vtimestamp v = (Vtimestamp) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
