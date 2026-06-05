package cn.geekcity.xiot.spec.time.day.custom.week.impl;

import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeek;

public class DayOfWeekIgnored implements DayOfWeek {

    @Override
    public String toString() {
        return "?";
    }

    @Override
    public boolean check(int day, int month, int _dayOfWeek, int year) {
        return true;
    }
}
