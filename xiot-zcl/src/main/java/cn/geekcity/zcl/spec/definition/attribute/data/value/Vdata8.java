package cn.geekcity.zcl.spec.definition.attribute.data.value;

import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;

import java.util.Objects;

public class Vdata8 extends DataValue {

    private final int value;

    public Vdata8() {
        value = 0;
    }

    public Vdata8(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    @Override
    public boolean lessEquals(DataValue maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vdata8 v = (Vdata8) maxValue;

        return this.value <= v.value;
    }

    @Override
    public boolean validate(DataValue minValue, DataValue maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vdata8 min = (Vdata8) minValue;
        Vdata8 max = (Vdata8) maxValue;

        if (this.value < min.value || this.value > max.value) {
            System.out.println("Vdata8.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }

//    @Override
//    public boolean validate(DataValue min, DataValue max, DataValue step) {
//        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
//            return false;
//        }
//
//        int minValue = ((Venum8) min).value;
//        int maxValue = ((Venum8) max).value;
//        int stepValue = ((Venum8) step).value;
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

    public static Vdata8 valueOf(Object value) {
        if (value instanceof Integer) {
            return new Vdata8((Integer) value);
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

        Vdata8 v = (Vdata8) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
