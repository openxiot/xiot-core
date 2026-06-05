package cn.geekcity.xiot.spec.time.day.custom.month;

import cn.geekcity.xiot.spec.time.cron.CronField;
import cn.geekcity.xiot.spec.time.day.custom.month.impl.*;

public class MonthFactory {

    public static CronField create(String value) {
        if (value.equals("*")) {
            return new MonthEvery();
        }

//        if (value.equals("?")) {
//            return new MonthIgnoredImpl();
//        }

        // 10-20
        String[] a = value.split("-");
        if (a.length == 2) {
            return MonthRange.of(a[0], a[1]);
        }

        // 1,3,5
        String[] b = value.split(",");
        if (b.length > 1) {
            return MonthList.of(b);
        }

        // 5/10
        String[] c = value.split("/");
        if (c.length == 2) {
            return MonthInterval.of(c[0], c[1]);
        }

       return MonthValue.of(value);
    }
}
