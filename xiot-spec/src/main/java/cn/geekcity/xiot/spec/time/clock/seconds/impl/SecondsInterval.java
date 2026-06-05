package cn.geekcity.xiot.spec.time.clock.seconds.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldInterval;

public class SecondsInterval extends CronFieldInterval {

    public static SecondsInterval of(String start, String interval) {
        return new SecondsInterval(
                Integer.parseInt(start),
                Integer.parseInt(interval)
        );
    }

    public SecondsInterval(int start, int interval) {
        super(start, interval);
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
