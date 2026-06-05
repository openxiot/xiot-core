package cn.geekcity.xiot.spec.time.day.custom.day.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldValue;
import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;

public class DayOfMonthValue extends CronFieldValue implements DayOfMonth {

    public static DayOfMonthValue of(String value) {
        return new DayOfMonthValue(Integer.parseInt(value));
    }

    public DayOfMonthValue(int value) {
        super(value);
    }

    @Override
    public int min() {
        return 0;
    }

    @Override
    public int max() {
        return 31;
    }

    @Override
    public boolean check(int day, int month, int year) {
        return check(day);
    }
}
