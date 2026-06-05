package cn.geekcity.xiot.spec.time.day.custom.year.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldInterval;

public class YearInterval extends CronFieldInterval {

    public static YearInterval of(String start, String interval) {
        return new YearInterval(
                Integer.parseInt(start),
                Integer.parseInt(interval)
        );
    }

    public YearInterval(int start, int interval) {
        super(start, interval);
    }

    @Override
    public int min() {
        return 1970;
    }

    @Override
    public int max() {
        return 2099;
    }
}
