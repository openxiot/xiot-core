package cn.geekcity.xiot.spec.time.clock.seconds;

import cn.geekcity.xiot.spec.time.clock.seconds.impl.*;
import cn.geekcity.xiot.spec.time.cron.CronField;

public class SecondsFactory {

    public static CronField create(String value) {
        if (value.equals("*")) {
            return new SecondsEvery();
        }

//        if (value.equals("?")) {
//            return new SecondsIgnoredImpl();
//        }

        // 10-20
        String[] a = value.split("-");
        if (a.length == 2) {
            return SecondsRange.of(a[0], a[1]);
        }

        // 1,3,5
        String[] b = value.split(",");
        if (b.length > 1) {
            return SecondsList.of(b);
        }

        // 5/10
        String[] c = value.split("/");
        if (c.length == 2) {
            return SecondsInterval.of(c[0], c[1]);
        }

        return SecondsValue.of(value);
    }
}
