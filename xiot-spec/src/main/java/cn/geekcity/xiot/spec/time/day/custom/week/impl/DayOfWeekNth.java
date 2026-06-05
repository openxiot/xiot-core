package cn.geekcity.xiot.spec.time.day.custom.week.impl;

import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeek;

import java.util.Calendar;

/**
 * # : 表示该月第n个星期x(x#n)，仅用星期域。如：星期：6#3，表示该月的第三个星期五。
 */
public class DayOfWeekNth implements DayOfWeek {

    private int dayOfWeek;
    private int whichWeek;

    public DayOfWeekNth(String dayOfWeek, String whichWeek) {
        this.dayOfWeek = Integer.parseInt(dayOfWeek);
        this.whichWeek = Integer.parseInt(whichWeek);

        if (this.dayOfWeek < 1 || this.dayOfWeek > 7) {
            throw new IllegalArgumentException("invalid value: " + dayOfWeek);
        }

        if (this.whichWeek < 1 || this.whichWeek > 6) {
            throw new IllegalArgumentException("invalid value: " + whichWeek);
        }
    }

    @Override
    public String toString() {
        return dayOfWeek + "#" + whichWeek;
    }

    @Override
    public boolean check(int day, int month, int _dayOfWeek, int year) {
        int dayOfMonth = dayOfMonth(month, year);
        if (dayOfMonth == 0) {
            throw new IllegalArgumentException("dayOfMonth error!");
        }

        return dayOfMonth == day;
    }

    private int dayOfMonth(int month, int year) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int firstWeekLength = 7 - dayOfWeek;

        switch (whichWeek) {
            case 1:
                if (dayOfWeek <= this.dayOfWeek) {
                    return this.dayOfWeek - dayOfWeek + 1;
                } else {
                    return 0;
                }

            case 2:
                return firstWeekLength + dayOfWeek;

            case 3:
                return firstWeekLength + 7 + dayOfWeek;

            case 4:
                return firstWeekLength + 14 + dayOfWeek;

            default:
                return 0;
        }
    }

    public int dayOfWeek() {
        return dayOfWeek;
    }

    public void dayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public int whichWeek() {
        return whichWeek;
    }

    public void whichWeek(int whichWeek) {
        this.whichWeek = whichWeek;
    }
}
