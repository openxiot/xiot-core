package cn.geekcity.xiot.spec.time.day.custom.day.impl;

import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;

import java.util.Calendar;

/**
 * LW: ‘L’和'W'可以一起组合在日字段使用。表示当月的最后一个工作日触发事件。
 */
public class DayOfMonthLastWeekday implements DayOfMonth {

    @Override
    public String toString() {
        return "LW";
    }

    @Override
    public boolean check(int day, int month, int year) {
        Calendar calendar = Calendar.getInstance();

        switch (month) {
            case 2:
                if (year % 4 == 0) {
                    calendar.set(Calendar.DAY_OF_MONTH, 29);
                } else {
                    calendar.set(Calendar.DAY_OF_MONTH, 28);
                }
                break;

            case 1:
            case 3:
            case 5:
            case 7:
            case 8:
            case 10:
            case 12:
                calendar.set(Calendar.DAY_OF_MONTH, 31);
                break;

            case 4:
            case 6:
            case 9:
            case 11:
                calendar.set(Calendar.DAY_OF_MONTH, 30);
                break;
        }

        int lastWeekday = calendar.get(Calendar.DAY_OF_MONTH);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        if (dayOfWeek == 6) {
            lastWeekday -= 1;
        }

        if (dayOfWeek == 7) {
            lastWeekday -= 2;
        }

        return lastWeekday == day;
    }
}
