package cn.geekcity.xiot.spec.time.day.custom.day.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldRange;
import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;

public class DayOfMonthRange extends CronFieldRange implements DayOfMonth {

    public static DayOfMonthRange of(String start, String end) {
        return new DayOfMonthRange(
                Integer.parseInt(start),
                Integer.parseInt(end)
        );
    }

    public DayOfMonthRange(int start, int end) {
        super(start, end);
    }

    @Override
    public int min() {
        return 1;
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
