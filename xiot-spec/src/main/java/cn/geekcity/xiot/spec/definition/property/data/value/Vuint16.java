package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vuint16 extends DataValue<Integer> {

    private final int value;

    public Vuint16() {
        value = 0;
    }

    public Vuint16(int value) {
        this.value = value;
    }

    public Vuint16(long value) {
        this.value = (int) value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vuint16 v = (Vuint16) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vuint16 min = (Vuint16) minValue;
        Vuint16 max = (Vuint16) maxValue;

        if (this.value < min.value || this.value > max.value) {
            System.out.println("Vuint16.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }
    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        int minValue = ((Vuint16) min).value;
        int maxValue = ((Vuint16) max).value;
        int stepValue = ((Vuint16) step).value;

        for (int v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        System.out.println("Vuint16.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);

        return false;
    }

    @Override
    public Integer rawValue() {
        return value;
    }

    public static Vuint16 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vuint16((Byte) value);
        }

        if (value instanceof Short) {
            return new Vuint16((Short) value);
        }

        if (value instanceof Integer) {
            return new Vuint16((Integer) value);
        }

        if (value instanceof Long) {
            return new Vuint16((Long) value);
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

        Vuint16 v = (Vuint16) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}