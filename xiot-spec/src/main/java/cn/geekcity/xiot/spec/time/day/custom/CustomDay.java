package cn.geekcity.xiot.spec.time.day.custom;

import cn.geekcity.xiot.spec.time.cron.CronField;
import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;
import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonthFactory;
import cn.geekcity.xiot.spec.time.day.custom.month.MonthFactory;
import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeek;
import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeekFactory;
import cn.geekcity.xiot.spec.time.day.custom.year.YearFactory;

public class CustomDay {

    public static CustomDay of(String value) {
        String[] a = value.split(" ");
        if (a.length == 3) {
            return new CustomDay(a[0], a[1], a[2]);
        }

        if (a.length == 4) {
            return new CustomDay(a[0], a[1], a[2], a[3]);
        }

        throw new IllegalArgumentException("invalid value: " + value);
    }

    private DayOfMonth dayOfMonth;
    private CronField month;
    private DayOfWeek dayOfWeek;
    private CronField year;

    public CustomDay(String f4, String f5, String f6) {
        this(
                DayOfMonthFactory.create(f4.trim()),
                MonthFactory.create(f5.trim()),
                DayOfWeekFactory.create(f6.trim())
        );
    }

    public CustomDay(String f4, String f5, String f6, String f7) {
        this(
                DayOfMonthFactory.create(f4.trim()),
                MonthFactory.create(f5.trim()),
                DayOfWeekFactory.create(f6.trim()),
                YearFactory.create(f7)
        );
    }

    public CustomDay(DayOfMonth dayOfMonth, CronField month, DayOfWeek dayOfWeek) {
        this.dayOfMonth = dayOfMonth;
        this.month = month;
        this.dayOfWeek = dayOfWeek;
    }

    public CustomDay(DayOfMonth dayOfMonth, CronField month, DayOfWeek dayOfWeek, CronField year) {
        this.dayOfMonth = dayOfMonth;
        this.month = month;
        this.dayOfWeek = dayOfWeek;
        this.year = year;
    }

    public DayOfMonth dayOfMonth() {
        return dayOfMonth;
    }

    public void dayOfMonth(DayOfMonth dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
    }

    public CronField month() {
        return month;
    }

    public void month(CronField month) {
        this.month = month;
    }

    public DayOfWeek dayOfWeek() {
        return dayOfWeek;
    }

    public void dayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public CronField year() {
        return year;
    }

    public void year(CronField year) {
        this.year = year;
    }

    public boolean check(int dayOfMonth, int month, int dayOfWeek, int year) {
        if (! this.dayOfMonth.check(dayOfMonth, month, year)) {
            return false;
        }

        if (! this.month.check(month)) {
            return false;
        }

        if (! this.dayOfWeek.check(dayOfMonth, month, dayOfWeek, year)) {
            return false;
        }

        if (this.year != null) {
            return this.year.check(year);
        }

        return true;
    }

    @Override
    public String toString() {
        if (this.year == null) {
            return String.format("%s %s %s", dayOfMonth, month, dayOfWeek);
        } else {
            return String.format("%s %s %s %s", dayOfMonth, month, dayOfWeek, year);
        }
    }
}
