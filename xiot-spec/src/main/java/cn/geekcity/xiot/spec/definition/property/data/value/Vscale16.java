package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

/**
 * 16-bit unsigned integer value with a scale factor declared on the property.
 * The raw value should be multiplied by the property's scale to get the actual value.
 */
public class Vscale16 extends DataValue<Integer> {

    private final int value;

    public Vscale16() {
        value = 0;
    }

    public Vscale16(int value) {
        this.value = value;
    }

    public Vscale16(long value) {
        this.value = (int) value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vscale16 v = (Vscale16) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vscale16 min = (Vscale16) minValue;
        Vscale16 max = (Vscale16) maxValue;

        if (this.value < min.value || this.value > max.value) {
            System.out.println("Vscale16.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        int minValue = ((Vscale16) min).value;
        int maxValue = ((Vscale16) max).value;
        int stepValue = ((Vscale16) step).value;

        for (int v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        System.out.println("Vscale16.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);

        return false;
    }

    @Override
    public Integer rawValue() {
        return value;
    }

    public static Vscale16 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vscale16((Byte) value);
        }

        if (value instanceof Short) {
            return new Vscale16((Short) value);
        }

        if (value instanceof Integer) {
            return new Vscale16((Integer) value);
        }

        if (value instanceof Long) {
            return new Vscale16((Long) value);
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

        Vscale16 v = (Vscale16) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
