package cn.geekcity.xiot.spec.time.day.custom.year.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldRange;

public class YearRange extends CronFieldRange {

    public static YearRange of(String start, String end) {
        return new YearRange(
                Integer.parseInt(start),
                Integer.parseInt(end)
        );
    }

    public YearRange(int start, int end) {
        super(start, end);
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