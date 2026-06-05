package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vint64 extends DataValue<Long> {

    private final long value;

    public Vint64() {
        value = 0;
    }

    public Vint64(int value) {
        this.value = value;
    }

    public Vint64(long value) {
        this.value = value;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vint64 v = (Vint64) maxValue;

        return this.value <= v.value;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vint64 min = (Vint64) minValue;
        Vint64 max = (Vint64) maxValue;

        if (this.value < min.value || this.value > max.value) {
            System.out.println("Vint64.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }
    @Override
    public <E extends DataValue<?>> boolean validate(E min, E max, E step) {
        if (min.getClass() != this.getClass() || max.getClass() != this.getClass() || step.getClass() != this.getClass()) {
            return false;
        }

        long minValue = ((Vint64) min).value;
        long maxValue = ((Vint64) max).value;
        long stepValue = ((Vint64) step).value;

        for (long v = minValue; v <= maxValue; v += stepValue) {
            if (v == this.value) {
                return true;
            }
        }

        System.out.println("Vint64.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);

        return false;
    }

    @Override
    public Long rawValue() {
        return value;
    }

    public static Vint64 valueOf(Object value) {
        if (value instanceof Integer) {
            return new Vint64((Integer) value);
        }

        if (value instanceof Long) {
            return new Vint64((Long) value);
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

        Vint64 v = (Vint64) o;
        return value == v.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
