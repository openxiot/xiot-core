package cn.geekcity.xiot.spec.time.clock.minutes.impl;

import cn.geekcity.xiot.spec.time.cron.CronField;

/**
 * * : 表示匹配该域的任意值。比如Minutes域使用*，就表示每分钟都会触发。
 */
public class MinutesEvery implements CronField {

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
        return 59;
    }
}
