package cn.geekcity.xiot.spec.time.day.custom.week.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldInterval;
import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeek;

public class DayOfWeekInterval extends CronFieldInterval implements DayOfWeek {

    public static DayOfWeekInterval of(String start, String interval) {
        return new DayOfWeekInterval(
                Integer.parseInt(start),
                Integer.parseInt(interval)
        );
    }

    public DayOfWeekInterval(int start, int interval) {
        super(start, interval);
    }

    @Override
    public int min() {
        return 0;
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
