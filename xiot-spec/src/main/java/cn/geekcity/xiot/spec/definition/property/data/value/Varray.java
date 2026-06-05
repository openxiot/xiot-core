package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.*;

public class Varray extends DataValue<List<Object>> {

    private final List<Object> value = new ArrayList<>();

    public Varray() {
    }

    public Varray(List<Object> value) {
        if (value != null) {
            this.value.addAll(value);
        }
    }

    @Override
    public List<Object> rawValue() {
        return value;
    }

    @SuppressWarnings("unchecked")
    public static Varray valueOf(Object value) {
        if (value instanceof List<?>) {
            return new Varray((List<Object>) value);
        }

        return null;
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

        Varray v = (Varray) o;
        return Objects.equals(value, v.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
