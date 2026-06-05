package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vint32 extends DataValue<Integer> {

    private final int value;

    public Vint32() {
        value = 0;
    }

    public Vint32(int value) {
        this.value = value;
    }

    public Vint32(long value) {
        this.value = (int) value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vint32 v = (Vint32) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vint32 min = (Vint32) minValue;
        Vint32 max = (Vint32) maxValue;

        if (this.value < min.value || this.value > max.value) {
            System.out.println("Vint32.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }
    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        int minValue = ((Vint32) min).value;
        int maxValue = ((Vint32) max).value;
        int stepValue = ((Vint32) step).value;

        for (int v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        System.out.println("Vint32.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);

        return false;
    }

    @Override
    public Integer rawValue() {
        return value;
    }

    public static Vint32 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vint32((Byte) value);
        }

        if (value instanceof Short) {
            return new Vint32((Short) value);
        }

        if (value instanceof Integer) {
            return new Vint32((Integer) value);
        }

        if (value instanceof Long) {
            return new Vint32((Long) value);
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

        Vint32 v = (Vint32) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
