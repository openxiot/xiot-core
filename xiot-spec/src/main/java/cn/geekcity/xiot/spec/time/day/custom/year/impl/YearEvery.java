package cn.geekcity.xiot.spec.time.day.custom.year.impl;

import cn.geekcity.xiot.spec.time.cron.CronField;

public class YearEvery implements CronField {

    @Override
    public String toString() {
        return "*";
    }

    @Override
    public boolean check(int year) {
        return true;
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
