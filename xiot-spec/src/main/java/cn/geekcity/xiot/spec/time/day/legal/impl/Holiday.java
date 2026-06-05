package cn.geekcity.xiot.spec.time.day.legal.impl;

import cn.geekcity.xiot.spec.time.day.legal.LegalDay;
import cn.geekcity.xiot.spec.time.service.DayService;

public class Holiday implements LegalDay {

    @Override
    public String toString() {
        return "holiday";
    }

    @Override
    public boolean check(int year, int month, int dayOfMonth, int dayOfWeek, DayService service) {
        return service.isHoliday(year, month, dayOfMonth, dayOfWeek);
    }
}
