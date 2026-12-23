package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.Objects;

public final class Vbool extends DataValue<Boolean> {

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

    @Override
    public Boolean rawValue() {
        return value;
    }

    public int intValue() {
        return value ? 1 : 0;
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

        Vbool vbool = (Vbool) o;
        return value == vbool.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}