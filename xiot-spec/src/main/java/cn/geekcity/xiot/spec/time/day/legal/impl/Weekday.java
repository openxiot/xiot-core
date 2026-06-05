package cn.geekcity.xiot.spec.time.day.legal.impl;

import cn.geekcity.xiot.spec.time.day.legal.LegalDay;
import cn.geekcity.xiot.spec.time.service.DayService;

public class Weekday implements LegalDay {

    @Override
    public String toString() {
        return "weekday";
    }

    @Override
    public boolean check(int year, int month, int dayOfMonth, int dayOfWeek, DayService service) {
        return service.isWeekday(year, month, dayOfMonth, dayOfWeek);
    }
}
