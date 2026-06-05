package cn.geekcity.xiot.spec.time.day.custom.day.impl;

import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;

import java.util.Calendar;

public class DayOfMonthLast implements DayOfMonth {

    @Override
    public String toString() {
        return "L";
    }

    @Override
    public boolean check(int day, int month, int year) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        int next = calendar.get(Calendar.DAY_OF_MONTH);
        return day > next;
    }
}
