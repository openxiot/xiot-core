package cn.geekcity.xiot.spec.definition.property.data.value;

import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.*;

public class Vcombination extends DataValue<Object> {

    private final Map<Integer, Object> value = new HashMap<>();

    public Vcombination() {
    }

    public Vcombination(Map<?, ?> value) {
        if (value != null) {
            for (Map.Entry<?, ?> e : value.entrySet()) {
                Object k = e.getKey();
                Object v = e.getValue();
                if (k instanceof Integer) {
                    Integer key = (Integer) k;
                    setValue(key, v);
                }
            }
        }
    }

    public Object getValue(Integer k) {
        return value.get(k);
    }

    public void setValue(Integer k, Object v) {
        value.put(k, v);
    }

    @Override
    public Map<Integer, Object> rawValue() {
        return value;
    }

    public static Vcombination valueOf(Object value) {
        if (value instanceof Map<?, ?>) {
            return new Vcombination((Map<?, ?>) value);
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

        Vcombination v = (Vcombination) o;
        return Objects.equals(value, v.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
