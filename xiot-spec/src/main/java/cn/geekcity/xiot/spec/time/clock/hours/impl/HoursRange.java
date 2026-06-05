package cn.geekcity.xiot.spec.time.clock.hours.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldRange;

public class HoursRange extends CronFieldRange {

    public static HoursRange of(String start, String end) {
        return new HoursRange(
                Integer.parseInt(start),
                Integer.parseInt(end)
        );
    }

    public HoursRange(int start, int end) {
        super(start, end);
    }

    @Override
    public boolean check(int value) {
        return false;
    }

    @Override
    public int min() {
        return 0;
    }

    @Override
    public int max() {
        return 23;
    }
}
