package cn.geekcity.xiot.spec.time.day.custom.week.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldValue;
import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeek;

public class DayOfWeekValue extends CronFieldValue implements DayOfWeek {

    public static DayOfWeekValue of(String value) {
        return new DayOfWeekValue(Integer.parseInt(value));
    }

    public DayOfWeekValue(int value) {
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
    public boolean check(int dayOfMonth, int month, int _dayOfWeek, int year) {
        return check(_dayOfWeek);
    }
}
