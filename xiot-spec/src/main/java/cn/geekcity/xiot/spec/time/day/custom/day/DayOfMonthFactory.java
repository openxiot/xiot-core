package cn.geekcity.xiot.spec.time.day.custom.day;

import cn.geekcity.xiot.spec.time.day.custom.day.impl.*;

public class DayOfMonthFactory {

    public static DayOfMonth create(String value) {
        if (value.equals("*")) {
            return new DayOfMonthEvery();
        }

        if (value.equals("?")) {
            return new DayOfMonthIgnored();
        }

        // 表示该月的最后一天
        if (value.equals("L")) {
            return new DayOfMonthLast();
        }

        // 表示当月的最后一个工作日
        if (value.endsWith("LW")) {
            return new DayOfMonthLastWeekday();
        }

        // "4W"表示距离4号最近的工作日（当月的）
        if (value.endsWith("W")) {
            return new DayOfMonthWeekday(value.replace("W", ""));
        }

        // 10-20
        String[] a = value.split("-");
        if (a.length == 2) {
            return DayOfMonthRange.of(a[0], a[1]);
        }

        // 1,3,5
        String[] b = value.split(",");
        if (b.length > 1) {
            return DayOfMonthList.of(b);
        }

        // 5/10
        String[] c = value.split("/");
        if (c.length == 2) {
            return DayOfMonthInterval.of(c[0], c[1]);
        }

        return DayOfMonthValue.of(value);
    }
}
