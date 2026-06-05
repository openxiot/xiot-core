package cn.geekcity.xiot.spec.time.clock.minutes;

import cn.geekcity.xiot.spec.time.clock.minutes.impl.*;
import cn.geekcity.xiot.spec.time.cron.CronField;

public class MinutesFactory {

    public static CronField create(String value) {
        if (value.equals("*")) {
            return new MinutesEvery();
        }

//        if (value.equals("?")) {
//            return new MinutesIgnoredImpl();
//        }

        // 10-20
        String[] a = value.split("-");
        if (a.length == 2) {
            return MinutesRange.of(a[0], a[1]);
        }

        // 1,3,5
        String[] b = value.split(",");
        if (b.length > 1) {
            return MinutesList.of(b);
        }

        // 5/10
        String[] c = value.split("/");
        if (c.length == 2) {
            return MinutesInterval.of(c[0], c[1]);
        }

        return MinutesValue.of(value);
    }
}
