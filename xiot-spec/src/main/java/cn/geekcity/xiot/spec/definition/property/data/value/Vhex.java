package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public class Vhex extends DataValue<String> {

    private final String value;

    public Vhex() {
        value = "";
    }

    public Vhex(String value) {
        this.value = value;
    }

    public int getIntegerValue() {
        return Integer.valueOf(value, 16);
    }

    @Override
    public String rawValue() {
        return value;
    }

    public static Vhex valueOf(Object value) {
        if (value instanceof String) {
            return new Vhex((String) value);
        }

        return null;
    }

    @Override
    public <E extends DataValue<?>> boolean lessEquals(E maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vhex max = (Vhex) maxValue;

        return this.getIntegerValue() <= max.getIntegerValue();
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass()) {
            return false;
        }

        Vhex min = (Vhex) minValue;
        Vhex max = (Vhex) maxValue;

        if (this.getIntegerValue() < min.getIntegerValue() || this.getIntegerValue() > max.getIntegerValue()) {
            System.out.println("Vhex.validate failed: " + value + " min: " + minValue + " max: " + maxValue);
            return false;
        }

        return true;
    }

    @Override
    public <E extends DataValue<?>> boolean validate(E minValue, E maxValue, E stepValue) {
        if (minValue.getClass() != this.getClass() || maxValue.getClass() != this.getClass() || stepValue.getClass() != this.getClass()) {
            return false;
        }

        Vhex min = (Vhex) minValue;
        Vhex max = (Vhex) maxValue;
        Vhex step = (Vhex) stepValue;

        for (int v = min.getIntegerValue(); v <= max.getIntegerValue(); v += step.getIntegerValue()) {
            if (v == this.getIntegerValue()) {
                return true;
            }
        }

        System.out.println("Vhex.validate failed: " + value + " min: " + minValue + " max: " + maxValue + " step: " + step);

        return false;
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Vhex vstring = (Vhex) o;
        return Objects.equals(value, vstring.value);
    }

    @Override
    public int hashCode() {

        return Objects.hash(value);
    }
}
