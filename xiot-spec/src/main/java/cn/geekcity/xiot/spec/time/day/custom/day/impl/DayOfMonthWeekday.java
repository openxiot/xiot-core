package cn.geekcity.xiot.spec.time.day.custom.day.impl;

import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;

import java.util.Calendar;

/**
 * W: 仅用在日的域中，表示距离当月给定日期最近的工作日（周一到周五），是单词"weekday"的缩写。
 * 比如："4W"表示距离4号最近的工作日（当月的）触发；
 * （1）当4号就是工作日时，则表示当天触发；当4号为周六时，则表示3号（周五）触发；
 * （2）当4号为周日时，则表示在5号（周一）触发；
 * 比如："1W"表示距离1号最近的工作日触发事件，但是，该工作日只算当月的。
 * 假如当月1号是周六，则"1W"表示在当月3号（周一）触发。就算上个月的最后一天是工作日，也不会触发。
 */
public class DayOfMonthWeekday implements DayOfMonth {

    private int day;

    public DayOfMonthWeekday(String day) {
        this.day = Integer.parseInt(day);
    }

    @Override
    public String toString() {
        return day + "W";
    }

    @Override
    public boolean check(int day, int month, int year) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, this.day);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int weekday = 0;

        switch (dayOfWeek) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
                weekday = this.day;
                break;

            case 6:
                weekday = this.day - 1;
                if (weekday == 0) {
                    weekday = this.day + 2;
                }
                break;

            case 7:
                weekday = this.day + 1;
                break;
        }

        return (day == weekday);
    }

    public int day() {
        return day;
    }

    public void day(int day) {
        this.day = day;
    }
}
