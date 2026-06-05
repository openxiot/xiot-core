package cn.geekcity.xiot.spec.time.cron;

import cn.geekcity.xiot.spec.utils.StringUtils;

import java.util.ArrayList;
import java.util.List;

public abstract class CronFieldList implements CronField {

    private List<Integer> values = new ArrayList<>();

    public CronFieldList(List<Integer> values) {
        for (Integer value : values) {
            if (value < min() || value > max()) {
                throw new IllegalArgumentException("invalid value: " + value);
            }

            this.values.add(value);
        }
    }

    @Override
    public String toString() {
        return StringUtils.join(this.values, ",");
    }

    @Override
    public boolean check(int value) {
        return values.contains(value);
    }

    public List<Integer> values() {
        return values;
    }

    public void values(List<Integer> values) {
        this.values = values;
    }
}
