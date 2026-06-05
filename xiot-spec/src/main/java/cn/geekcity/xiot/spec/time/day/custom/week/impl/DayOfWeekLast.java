package cn.geekcity.xiot.spec.time.day.custom.week.impl;

import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeek;

import java.util.Calendar;

/**
 * L : 表示最后，是单词"last"的缩写（最后一天或最后一个星期几）；
 * 仅出现在日和星期的域中。用在日则表示该月的最后一天，用在星期则表示该月的最后一个星期。
 * 如：星期域上的值为5L，则表示该月最后一个星期的星期四。
 * 在使用'L'时，不要指定列表','或范围'-'，否则易导致出现意料之外的结果。
 */
public class DayOfWeekLast implements DayOfWeek {

    private int dayOfWeek;

    public DayOfWeekLast(String value) {
        this.dayOfWeek = Integer.parseInt(value);

        if (this.dayOfWeek < 1 || this.dayOfWeek > 7) {
            throw new IllegalArgumentException("invalid value: " + value);
        }
    }

    @Override
    public String toString() {
        return dayOfWeek + "L";
    }

    @Override
    public boolean check(int day, int month, int _dayOfWeek, int year) {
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

        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int interval = this.dayOfWeek - dayOfWeek;

        if (interval < 0) {
            // . . X . . Y .
            // 1 2 3 4 5 6 7
            // this.dayOfWeek = 3
            // dayOfWeek = 6
            // interval = -3
            // 倒退3天，计算出dayOfMonth
            calendar.add(Calendar.DAY_OF_MONTH, interval);
            dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        } else if (interval > 0) {
            // . . Y . . X .
            // 1 2 3 4 5 6 7
            // this.dayOfWeek = 3
            // dayOfWeek = 6
            // interval = 3
            // . . . . . X . . . Y . . X .
            // 1 2 3 4 5 6 7 1 2 3 4 5 6 7
            // 倒退3天，计算出dayOfMonth
            interval -= 7;
            calendar.add(Calendar.DAY_OF_MONTH, interval);
            dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        }

        return dayOfMonth == day;
    }

    public int dayOfWeek() {
        return dayOfWeek;
    }

    public void dayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
}
