package cn.geekcity.xiot.spec.time.day.custom.day.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldInterval;
import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;

public class DayOfMonthInterval extends CronFieldInterval implements DayOfMonth {

    public static DayOfMonthInterval of(String start, String interval) {
        return new DayOfMonthInterval(
                Integer.parseInt(start),
                Integer.parseInt(interval)
        );
    }

    public DayOfMonthInterval(int start, int interval) {
        super(start, interval);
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
