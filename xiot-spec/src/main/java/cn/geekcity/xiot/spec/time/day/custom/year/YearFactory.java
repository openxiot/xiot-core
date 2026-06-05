package cn.geekcity.xiot.spec.time.day.custom.year;

import cn.geekcity.xiot.spec.time.cron.CronField;
import cn.geekcity.xiot.spec.time.day.custom.year.impl.*;

public class YearFactory {

    public static CronField create(String value) {
        if (value.equals("*")) {
            return new YearEvery();
        }

//        if (value.equals("?")) {
//            return new YearIgnoredImpl();
//        }

        // 10-20
        String[] a = value.split("-");
        if (a.length == 2) {
            return YearRange.of(a[0], a[1]);
        }

        // 1,3,5
        String[] b = value.split(",");
        if (b.length > 1) {
            return YearList.of(b);
        }

        // 5/10
        String[] c = value.split("/");
        if (c.length == 2) {
            return YearInterval.of(c[0], c[1]);
        }

        return YearValue.of(value);
    }
}
