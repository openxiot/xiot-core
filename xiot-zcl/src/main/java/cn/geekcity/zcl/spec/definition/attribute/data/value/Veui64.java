package cn.geekcity.zcl.spec.definition.attribute.data.value;

import cn.geekcity.zcl.spec.definition.attribute.data.DataValue;

import java.math.BigInteger;
import java.util.Objects;

public class Veui64 extends DataValue {

    private final BigInteger value;

    public Veui64() {
        value = BigInteger.valueOf(0);;
    }

    public Veui64(int value) {
        this.value = BigInteger.valueOf(value);
    }

    public Veui64(long value) {
        this.value = BigInteger.valueOf(value);
    }

    public Veui64(BigInteger value) {
        this.value = value;
    }

    public BigInteger getValue() {
        return value;
    }

    @Override
    public Object getObjectValue() {
        return value;
    }

    @Override
    public boolean lessEquals(DataValue maxValue) {
        if (maxValue.getClass() != this.getClass()) {
            return false;
        }

        Veui64 max = (Veui64) maxValue;

        return (this.value.compareTo(max.value) < 0);
    }

    @Override
    public String toString() {
        return value.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Veui64 vstring = (Veui64) o;
        return Objects.equals(value, vstring.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    public static Veui64 valueOf(Object value) {
        if (value instanceof Integer) {
            return new Veui64((Integer) value);
        }

        if (value instanceof Long) {
            return new Veui64((Long) value);
        }

        if (value instanceof BigInteger) {
            return new Veui64((BigInteger) value);
        }

        return null;
    }
}
