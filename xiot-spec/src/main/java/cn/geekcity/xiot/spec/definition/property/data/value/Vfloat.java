package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.math.BigDecimal;

public class Vfloat extends DataValue<Double> {

    private final double value;

    public Vfloat() {
        value = 0.0f;
    }

    public Vfloat(float value) {
        this.value = value;
    }

    public Vfloat(double value) {
        this.value = value;
    }

    public Vfloat(int value) {
        this.value = (float)value;
    }

//    public float getValue() {
//        return ((Double) value).floatValue();
////        if (value instanceof Float) {
////            return (float) value;
////        }
////
////        if (value instanceof Double) {
////            return ((Double) value).floatValue();
////        }
////
////        return 0.0f;
//    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vfloat v = (Vfloat) maxValue;

        return this.rawValue() <= v.rawValue();
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vfloat min = (Vfloat) minValue;
        Vfloat max = (Vfloat) maxValue;

        if (this.rawValue() < min.rawValue() || this.rawValue() > max.rawValue()) {
            System.out.println("Vfloat.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        double minValue = ((Vfloat)min).rawValue();
        double maxValue = ((Vfloat)max).rawValue();
        double stepValue = ((Vfloat)step).rawValue();

        if (this.rawValue() < minValue || this.rawValue() > maxValue) {
            System.out.println("Vfloat.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        long minLong = toLong(minValue);
        long stepLong = toLong(stepValue);
        long valueLong = toLong(this.value);

        return  (valueLong - minLong) % stepLong == 0;
//        for (float v = minValue; v <= maxValue; v += stepValue) {
//            if (Math.abs(v - this.getValue()) < 0.00001f) {
//                return true;
//            }
//        }
//
//        System.out.println("Vfloat.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);
//
//        return false;
    }

    private long toLong(double num) {
        Double numFloat = num * 10000000;
        long result = numFloat.longValue();
        return (result + 1) / 10 * 10;
    }

    @Override
    public Double rawValue() {
        return value;
    }

    public static Vfloat valueOf(Object value) {
        if (value instanceof Float) {
            return new Vfloat((Float) value);
        }

        if (value instanceof Double) {
            return new Vfloat((Double) value);
        }

        if (value instanceof Integer) {
            return new Vfloat((Integer)value);
        }

        if (value instanceof BigDecimal) {
            return new Vfloat(((BigDecimal) value).doubleValue());
        }

        return null;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
