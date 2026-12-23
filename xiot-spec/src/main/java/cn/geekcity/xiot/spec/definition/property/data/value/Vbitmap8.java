package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vbitmap8 extends DataValue<Integer> {

    private final int value;

    public Vbitmap8() {
        value = 0;
    }

    public Vbitmap8(int value) {
        this.value = value;
    }

    public Vbitmap8(long value) {
        this.value = (int) value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vbitmap8 v = (Vbitmap8) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vbitmap8 min = (Vbitmap8) minValue;
        Vbitmap8 max = (Vbitmap8) maxValue;

        if (this.value < min.value || this.value > max.value) {
            System.out.println("Vbitmap8.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        int minValue = ((Vbitmap8) min).value;
        int maxValue = ((Vbitmap8) max).value;
        int stepValue = ((Vbitmap8) step).value;

        for (int v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        System.out.println("Vbitmap8.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);

        return false;
    }

    @Override
    public Integer rawValue() {
        return value;
    }

    public static Vbitmap8 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vbitmap8((Byte) value);
        }

        if (value instanceof Short) {
            return new Vbitmap8((Short) value);
        }

        if (value instanceof Integer) {
            return new Vbitmap8((Integer) value);
        }

        if (value instanceof Long) {
            return new Vbitmap8((Long) value);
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

        Vbitmap8 v = (Vbitmap8) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
