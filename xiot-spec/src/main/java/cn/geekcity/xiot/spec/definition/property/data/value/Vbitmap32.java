package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vbitmap32 extends DataValue<Long> {

    private final long value;

    public Vbitmap32() {
        value = 0;
    }

    public Vbitmap32(int value) {
        this.value = value;
    }

    public Vbitmap32(long value) {
        this.value = value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vbitmap32 v = (Vbitmap32) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vbitmap32 min = (Vbitmap32) minValue;
        Vbitmap32 max = (Vbitmap32) maxValue;

        return this.value >= min.value && this.value <= max.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        long minValue = ((Vbitmap32) min).value;
        long maxValue = ((Vbitmap32) max).value;
        long stepValue = ((Vbitmap32) step).value;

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

    public static Vbitmap32 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vbitmap32((Byte) value);
        }

        if (value instanceof Short) {
            return new Vbitmap32((Short) value);
        }

        if (value instanceof Integer) {
            return new Vbitmap32((Integer) value);
        }

        if (value instanceof Long) {
            return new Vbitmap32((Long) value);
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

        Vbitmap32 v = (Vbitmap32) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
