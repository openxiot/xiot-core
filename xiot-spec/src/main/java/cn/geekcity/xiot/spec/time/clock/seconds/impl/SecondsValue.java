package cn.geekcity.xiot.spec.time.clock.seconds.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldValue;

public class SecondsValue extends CronFieldValue {

    public static SecondsValue of(String value) {
        return new SecondsValue(Integer.parseInt(value));
    }

    public SecondsValue(int value) {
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
