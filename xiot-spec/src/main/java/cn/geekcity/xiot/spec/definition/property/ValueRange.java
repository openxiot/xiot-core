package cn.geekcity.xiot.spec.definition.property;

import cn.geekcity.xiot.spec.definition.property.data.DataFormat;
import cn.geekcity.xiot.spec.definition.property.data.DataValue;

import java.util.ArrayList;
import java.util.List;

public class ValueRange<T> implements ConstraintValue<T> {

    private DataFormat format;
    private DataValue<T> minValue;
    private DataValue<T> maxValue;
    private DataValue<T> stepValue;
    private boolean hasStep;

    public ValueRange(DataFormat format, List<Object> list) {
        if (list.size() == 2) {
            this.init(format, list.get(0), list.get(1), null);
        } else if (list.size() == 3) {
            this.init(format, list.get(0), list.get(1), list.get(2));
        } else {
            throw new IllegalArgumentException("value list is null");
        }
    }

    public ValueRange(DataFormat format, Object min, Object max) {
        this.init(format, min, max, null);
    }

    public ValueRange(DataFormat format, Object min, Object max, Object step) {
        this.init(format, min, max, step);
    }

    private void init(DataFormat format, Object min, Object max, Object step) {
        this.format = format;
        this.minValue = format.createValue(min);
        this.maxValue = format.createValue(max);

        if (this.minValue == null) {
            throw new IllegalArgumentException("minValue invalid: " + min.getClass().getSimpleName() + " => " + min);
        }

        if (this.maxValue == null) {
            throw new IllegalArgumentException("maxValue invalid: " + max.getClass().getSimpleName() + " => " + max);
        }

        if (step != null) {
            this.stepValue = format.createValue(step);
            this.hasStep = true;
            if (this.stepValue == null) {
                throw new IllegalArgumentException("stepValue invalid: " + step.getClass().getSimpleName() + " => " + step);
            }
        }
        else {
            this.stepValue = null;
            this.hasStep = false;
        }

        if (! format.check(minValue, maxValue, stepValue)) {
            throw new IllegalArgumentException("check(min, max, step) failed, min: " + min + " max: "+ max + " step:"+ step);
        }
    }

    @Override
    public boolean validate(DataValue<T> value) {
        return format.validate(value, minValue, maxValue, hasStep ? stepValue : null);
    }

    public DataValue<T> minValue() {
        return minValue;
    }

    public DataValue<T> maxValue() {
        return maxValue;
    }

    public DataValue<T> stepValue() {
        return stepValue;
    }

    public List<Object> toList() {
        List<Object> list = new ArrayList<>();

        list.add(minValue.rawValue());
        list.add(maxValue.rawValue());

        if (hasStep) {
            list.add(stepValue.rawValue());
        }

        return list;
    }
}