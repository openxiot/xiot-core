package cn.geekcity.xiot.spec.time.day.custom.month.impl;

import cn.geekcity.xiot.spec.time.cron.CronField;

public class MonthEvery implements CronField {

    @Override
    public String toString() {
        return "*";
    }

    @Override
    public boolean check(int month) {
        return true;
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
