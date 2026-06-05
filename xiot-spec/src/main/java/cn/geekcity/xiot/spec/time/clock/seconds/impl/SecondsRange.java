package cn.geekcity.xiot.spec.time.clock.seconds.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldRange;

public class SecondsRange extends CronFieldRange {

    public static SecondsRange of(String start, String end) {
        return new SecondsRange(
                Integer.parseInt(start),
                Integer.parseInt(end)
        );
    }

    public SecondsRange(int start, int end) {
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
