package cn.geekcity.xiot.spec.time.day.custom.week.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldRange;
import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeek;

public class DayOfWeekRange extends CronFieldRange implements DayOfWeek {


    public static DayOfWeekRange of(String start, String end) {
        return new DayOfWeekRange(
                Integer.parseInt(start),
                Integer.parseInt(end)
        );
    }

    public DayOfWeekRange(int start, int end) {
        super(start, end);
    }

    @Override
    public int min() {
        return 1;
    }

    @Override
    public int max() {
        return 7;
    }

    @Override
    public boolean check(int dayOfMonth, int month, int _dayOfWeek, int year) {
        return check(_dayOfWeek);
    }
}
