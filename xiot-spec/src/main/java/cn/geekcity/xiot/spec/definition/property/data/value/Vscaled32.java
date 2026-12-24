package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

/**
 * 32-bit signed integer value with a scale factor declared on the property.
 * The raw value should be multiplied by the property's scale to get the actual value.
 */
public class Vscaled32 extends DataValue<Integer> {

    private final int value;

    public Vscaled32() {
        value = 0;
    }

    public Vscaled32(int value) {
        this.value = value;
    }

    public Vscaled32(long value) {
        this.value = (int) value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vscaled32 v = (Vscaled32) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vscaled32 min = (Vscaled32) minValue;
        Vscaled32 max = (Vscaled32) maxValue;

        return this.value >= min.value && this.value <= max.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        int minValue = ((Vscaled32) min).value;
        int maxValue = ((Vscaled32) max).value;
        int stepValue = ((Vscaled32) step).value;

        for (int v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Integer rawValue() {
        return value;
    }

    public static Vscaled32 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vscaled32((Byte) value);
        }

        if (value instanceof Short) {
            return new Vscaled32((Short) value);
        }

        if (value instanceof Integer) {
            return new Vscaled32((Integer) value);
        }

        if (value instanceof Long) {
            return new Vscaled32((Long) value);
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

        Vscaled32 v = (Vscaled32) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
