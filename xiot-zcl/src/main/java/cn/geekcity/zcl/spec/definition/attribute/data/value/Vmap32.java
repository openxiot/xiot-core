package cn.geekcity.zcl.spec.definition.attribute.data.value;

import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;

import java.util.Objects;

public class Vmap32 extends DataValue {

    private final int value;

    public Vmap32() {
        value = 0;
    }

    public Vmap32(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

//    @Override
//    public boolean lessEquals(DataValue maxValue) {
//        if (maxValue.getClass() != this.getClass()) {
//            return false;
//        }
//
//        Vmap32 v = (Vmap32) maxValue;
//
//        return this.value <= v.value;
//    }
//
//    @Override
//    public boolean validate(DataValue minValue, DataValue maxValue) {
//        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
//            return false;
//        }
//
//        Vmap32 min = (Vmap32) minValue;
//        Vmap32 max = (Vmap32) maxValue;
//
//        if (this.value < min.value || this.value > max.value) {
//            System.out.println("Vuint8.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
//            return false;
//        }
//
//        return true;
//    }
//    @Override
//    public boolean validate(DataValue min, DataValue max, DataValue step) {
//        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
//            return false;
//        }
//
//        int minValue = ((Vmap32) min).value;
//        int maxValue = ((Vmap32) max).value;
//        int stepValue = ((Vmap32) step).value;
//
//        for (int v = minValue; v <= maxValue; v += stepValue) {
//            if (v == this.value) {
//                return true;
//            }
//        }
//
//        System.out.println("Vuint8.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);
//
//        return false;
//    }

    @Override
    public Object getObjectValue() {
        return value;
    }

    public static Vmap32 valueOf(Object value) {
        if (value instanceof Integer) {
            return new Vmap32((Integer) value);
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

        Vmap32 v = (Vmap32) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
