package cn.geekcity.xiot.spec.time.day.legal;

import cn.geekcity.xiot.spec.time.service.DayService;

public interface LegalDay {

    boolean check(int year, int month, int dayOfMonth, int dayOfWeek, DayService service);
}
