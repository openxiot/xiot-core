package cn.geekcity.xiot.spec.time.clock.hours.impl;

import cn.geekcity.xiot.spec.time.cron.CronField;

public class HoursEvery implements CronField {

    @Override
    public String toString() {
        return "*";
    }

    @Override
    public boolean check(int value) {
        return true;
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
