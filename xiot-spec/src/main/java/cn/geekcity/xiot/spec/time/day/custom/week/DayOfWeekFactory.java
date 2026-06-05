package cn.geekcity.xiot.spec.time.day.custom.week;

import cn.geekcity.xiot.spec.time.day.custom.week.impl.*;

public class DayOfWeekFactory {

    public static DayOfWeek create(String value) {
        if (value.equals("*")) {
            return new DayOfWeekEvery();
        }

        if (value.equals("?")) {
            return new DayOfWeekIgnored();
        }

        // 10-20
        String[] a = value.split("-");
        if (a.length == 2) {
            return DayOfWeekRange.of(a[0], a[1]);
        }

        // 1,3,5
        String[] b = value.split(",");
        if (b.length > 1) {
            return DayOfWeekList.of(b);
        }

        // 5/10
        String[] c = value.split("/");
        if (c.length == 2) {
            return DayOfWeekInterval.of(c[0], c[1]);
        }

        // 5#3，表示该月的第三个星期五
        String[] d = value.split("#");
        if (d.length == 2) {
            return new DayOfWeekNth(d[0], d[1]);
        }

        // 星期域上的值为5L，则表示该月最后一个星期的星期四
        if (value.endsWith("L")) {
            return new DayOfWeekLast(value.replace("L", ""));
        }

        return DayOfWeekValue.of(value);
    }
}
