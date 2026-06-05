package cn.geekcity.xiot.spec.time.day.custom.month.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldInterval;

public class MonthInterval extends CronFieldInterval {

    public static MonthInterval of(String start, String interval) {
        return new MonthInterval(
                Integer.parseInt(start),
                Integer.parseInt(interval)
        );
    }

    public MonthInterval(int start, int interval) {
        super(start, interval);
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
