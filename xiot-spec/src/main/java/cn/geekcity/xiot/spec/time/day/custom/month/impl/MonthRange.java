package cn.geekcity.xiot.spec.time.day.custom.month.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldRange;

public class MonthRange extends CronFieldRange {

    public static MonthRange of(String start, String end) {
        return new MonthRange(
                Integer.parseInt(start),
                Integer.parseInt(end)
        );
    }

    public MonthRange(int start, int end) {
        super(start, end);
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
