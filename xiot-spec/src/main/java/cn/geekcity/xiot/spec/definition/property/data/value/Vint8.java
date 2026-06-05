package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vint8 extends DataValue<Integer> {

    private final int value;

    public Vint8() {
        value = 0;
    }

    public Vint8(byte value) {
        this.value = value;
    }

    public Vint8(short value) {
        this.value = value;
    }

    public Vint8(int value) {
        this.value = value;
    }

    public Vint8(long value) {
        this.value = (int) value;
    }

//    @Override
//    public boolean lessEquals(DataValue<Integer> maxValue) {
//        if (maxValue.getClass() != this.getClass()) {
//            return false;
//        }
//
//        Vint8 v = (Vint8) maxValue;
//
//        return this.value <= v.value;
//    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vint8 v = (Vint8) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vint8 min = (Vint8) minValue;
        Vint8 max = (Vint8) maxValue;

        if (this.value < min.value || this.value > max.value) {
            System.out.println("Vint8.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        int minValue = ((Vint8) min).value;
        int maxValue = ((Vint8) max).value;
        int stepValue = ((Vint8) step).value;

        for (int v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        System.out.println("Vint8.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);

        return false;
    }

    @Override
    public Integer rawValue() {
        return value;
    }

    public static Vint8 valueOf(Object value) {
        if (value instanceof Byte) {
            return new Vint8((Byte) value);
        }

        if (value instanceof Short) {
            return new Vint8((Short) value);
        }

        if (value instanceof Integer) {
            return new Vint8((Integer) value);
        }

        if (value instanceof Long) {
            return new Vint8((Long) value);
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

        Vint8 vint8 = (Vint8) o;
        return value == vint8.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
