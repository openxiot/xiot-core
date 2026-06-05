package cn.geekcity.xiot.spec.time.day.legal;

import cn.geekcity.xiot.spec.time.day.legal.impl.Holiday;
import cn.geekcity.xiot.spec.time.day.legal.impl.Weekday;

public class LegalDayFactory {

    public static LegalDay create(String value) {
        switch (value) {
            case "weekday":
                return new Weekday();

            case "holiday":
                return new Holiday();

            default:
                throw new IllegalArgumentException("invalid value: " + value);
        }
    }
}
