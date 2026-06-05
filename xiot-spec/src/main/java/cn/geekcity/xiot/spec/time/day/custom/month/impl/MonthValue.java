package cn.geekcity.xiot.spec.time.day.custom.month.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldValue;

public class MonthValue extends CronFieldValue {

    public static MonthValue of(String value) {
        return new MonthValue(Integer.parseInt(value));
    }

    public MonthValue(int value) {
        super(value);
    }

    @Override
    public int min() {
        return 1;
    }

    @Override
    public int max() {
        return 12;
    }
}
