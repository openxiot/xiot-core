package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

/**
 * 32-bit unsigned integer value with a scale factor declared on the property.
 * The raw value should be multiplied by the property's scale to get the actual value.
 */
public class Vscale32 extends DataValue<Long> {

    private final long value;

    public Vscale32() {
        value = 0;
    }

    public Vscale32(int value) {
        this.value = value;
    }

    public Vscale32(long value) {
        this.value = value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vscale32 v = (Vscale32) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vscale32 min = (Vscale32) minValue;
        Vscale32 max = (Vscale32) maxValue;

        return this.value >= min.value && this.value <= max.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        long minValue = ((Vscale32) min).value;
        long maxValue = ((Vscale32) max).value;
        long stepValue = ((Vscale32) step).value;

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

    public static Vscale32 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vscale32((Byte) value);
        }

        if (value instanceof Short) {
            return new Vscale32((Short) value);
        }

        if (value instanceof Integer) {
            return new Vscale32((Integer) value);
        }

        if (value instanceof Long) {
            return new Vscale32((Long) value);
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

        Vscale32 v = (Vscale32) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
