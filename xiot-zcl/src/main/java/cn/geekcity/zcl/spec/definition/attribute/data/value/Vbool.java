package cn.geekcity.zcl.spec.definition.attribute.data.value;

import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;

public final class Vbool extends DataValue {

    private final boolean value;

    public Vbool() {
        value = false;
    }

    public Vbool(boolean value) {
        this.value = value;
    }

    public Vbool(int value) {
        this.value = (value == 1);
    }

//    public Vbool(String value) {
//        this.value = Boolean.parseBoolean(value);
//    }

    public boolean getValue() {
        return value;
    }

    @Override
    public Object getObjectValue() {
        return value ? 1 : 0;
    }

    @Override
    public boolean lessEquals(DataValue maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        return true;
    }

//    @Override
//    public boolean validate(DataValue minValue, DataValue maxValue) {
//        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
//            return false;
//        }
//
//        Vint8 min = (Vint8) minValue;
//        Vint8 max = (Vint8) maxValue;
//
//        if (this.value < min.value || this.value > max.value) {
//            System.out.println("Vint8.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
//            return false;
//        }
//
//        return true;
//    }
//
//    @Override
//    public boolean validate(DataValue min, DataValue max, DataValue step) {
//        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
//            return false;
//        }
//
//        int minValue = ((Vint8) min).value;
//        int maxValue = ((Vint8) max).value;
//        int stepValue = ((Vint8) step).value;
//
//        for (int v = minValue; v <= maxValue; v += stepValue) {
//            if (v == this.value) {
//                return true;
//            }
//        }
//
//        System.out.println("Vint8.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);
//
//        return false;
//    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static Vbool valueOf(Object value) {
        if (value instanceof Boolean) {
            return new Vbool((Boolean)value);
        }

        if (value instanceof Integer) {
            return new Vbool((Integer)value);
        }

//        if (value instanceof String) {
//            return new Vbool((String)value);
//        }

        return null;
    }
}