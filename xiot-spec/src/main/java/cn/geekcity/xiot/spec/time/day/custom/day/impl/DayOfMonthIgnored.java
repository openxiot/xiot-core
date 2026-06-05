package cn.geekcity.xiot.spec.time.day.custom.day.impl;

import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;

public class DayOfMonthIgnored implements DayOfMonth {

    @Override
    public String toString() {
        return "?";
    }

    @Override
    public boolean check(int day, int month, int year) {
        return true;
    }
}
