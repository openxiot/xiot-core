package cn.geekcity.zcl.spec.definition.attribute.data.value;

import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;

import java.util.Objects;

public class Voctstr extends DataValue {

    private final int value;

    public Voctstr() {
        value = 0;
    }

    public Voctstr(int value) {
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
//        Voctstr v = (Voctstr) maxValue;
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
//        Voctstr min = (Voctstr) minValue;
//        Voctstr max = (Voctstr) maxValue;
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
//        int minValue = ((Voctstr) min).value;
//        int maxValue = ((Voctstr) max).value;
//        int stepValue = ((Voctstr) step).value;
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

    public static Voctstr valueOf(Object value) {
        if (value instanceof Integer) {
            return new Voctstr((Integer) value);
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

        Voctstr v = (Voctstr) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
