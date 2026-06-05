package cn.geekcity.xiot.spec.time.clock.minutes.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldValue;

public class MinutesValue extends CronFieldValue {

    public static MinutesValue of(String value) {
        return new MinutesValue(Integer.parseInt(value));
    }

    public MinutesValue(int value) {
        super(value);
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
