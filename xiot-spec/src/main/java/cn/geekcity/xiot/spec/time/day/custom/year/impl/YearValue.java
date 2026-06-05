package cn.geekcity.xiot.spec.time.day.custom.year.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldValue;

public class YearValue extends CronFieldValue {

    public static YearValue of(String value) {
        return new YearValue(Integer.parseInt(value));
    }

    public YearValue(int value) {
        super(value);
    }

    @Override
    public int min() {
        return 0;
    }

    @Override
    public int max() {
        return 59;
    }
}
