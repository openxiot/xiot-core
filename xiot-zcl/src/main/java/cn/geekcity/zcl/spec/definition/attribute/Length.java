package cn.geekcity.zcl.spec.definition.attribute;

import java.util.ArrayList;
import java.util.List;

public class Length {

    private long min;
    private long max;

    public Length(long min, long max) {
        this.min = min;
        this.max = max;
    }

    public long min() {
        return min;
    }

    public Length min(long min) {
        this.min = min;
        return this;
    }

    public long max() {
        return max;
    }

    public Length max(long max) {
        this.max = max;
        return this;
    }

    public List<Long> toList() {
        List<Long> list = new ArrayList<>();
        list.add(min);
        list.add(max);
        return list;
    }

    public static Length valueOf(List<Object> list) {
        if (list.size() != 2) {
            return null;
        }

        Object minValue = list.get(0);
        Object maxValue = list.get(1);

        long min = 0;
        long max = 0;

        if (minValue instanceof Integer)  {
            min = (Integer) minValue;
        }

        if (maxValue instanceof Integer)  {
            max = (Integer) maxValue;
        }

        if (minValue instanceof Long)  {
            min = (Long) minValue;
        }

        if (maxValue instanceof Long)  {
            max = (Long) maxValue;
        }

        return new Length(min, max);
    }
}
