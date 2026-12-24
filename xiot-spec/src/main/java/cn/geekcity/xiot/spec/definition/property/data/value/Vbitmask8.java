package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vbitmask8 extends DataValue<Integer> {

    private final int value;

    public Vbitmask8() {
        value = 0;
    }

    public Vbitmask8(int value) {
        this.value = value;
    }

    public Vbitmask8(long value) {
        this.value = (int) value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vbitmask8 v = (Vbitmask8) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vbitmask8 min = (Vbitmask8) minValue;
        Vbitmask8 max = (Vbitmask8) maxValue;

        if (this.value < min.value || this.value > max.value) {
            System.out.println("Vbitmask8.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        int minValue = ((Vbitmask8) min).value;
        int maxValue = ((Vbitmask8) max).value;
        int stepValue = ((Vbitmask8) step).value;

        for (int v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        System.out.println("Vbitmask8.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);

        return false;
    }

    @Override
    public Integer rawValue() {
        return value;
    }

    public static Vbitmask8 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vbitmask8((Byte) value);
        }

        if (value instanceof Short) {
            return new Vbitmask8((Short) value);
        }

        if (value instanceof Integer) {
            return new Vbitmask8((Integer) value);
        }

        if (value instanceof Long) {
            return new Vbitmask8((Long) value);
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

        Vbitmask8 v = (Vbitmask8) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
