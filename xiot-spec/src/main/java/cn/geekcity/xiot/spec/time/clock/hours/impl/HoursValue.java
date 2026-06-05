package cn.geekcity.xiot.spec.time.clock.hours.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldValue;

public class HoursValue extends CronFieldValue {

    public static HoursValue of(String value) {
        return new HoursValue(Integer.parseInt(value));
    }

    public HoursValue(int value) {
        super(value);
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
