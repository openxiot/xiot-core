package cn.geekcity.xiot.spec.time.service;

public interface DayService {

    boolean isWeekday(int year, int month, int dayOfMonth, int dayOfWeek);

    boolean isHoliday(int year, int month, int dayOfMonth, int dayOfWeek);
}
