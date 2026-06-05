package cn.geekcity.xiot.spec.time.clock.hours;

import cn.geekcity.xiot.spec.time.clock.hours.impl.*;
import cn.geekcity.xiot.spec.time.cron.CronField;

public class HoursFactory {

    public static CronField create(String value) {
        if (value.equals("*")) {
            return new HoursEvery();
        }

//        if (value.equals("?")) {
//            return new HoursIgnoredImpl();
//        }

        // 10-20
        String[] a = value.split("-");
        if (a.length == 2) {
            return HoursRange.of(a[0], a[1]);
        }

        // 1,3,5
        String[] b = value.split(",");
        if (b.length > 1) {
            return HoursList.of(b);
        }

        // 5/10
        String[] c = value.split("/");
        if (c.length == 2) {
            return HoursInterval.of(c[0], c[1]);
        }

        return HoursValue.of(value);
    }
}
