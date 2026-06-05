package cn.geekcity.xiot.spec.time.day.custom.week.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldList;
import cn.geekcity.xiot.spec.time.day.custom.week.DayOfWeek;

import java.util.ArrayList;
import java.util.List;

public class DayOfWeekList extends CronFieldList implements DayOfWeek {

    public static DayOfWeekList of(String[] values) {
        List<Integer> list = new ArrayList<>();

        for (String value : values) {
            list.add(Integer.parseInt(value));
        }

        return new DayOfWeekList(list);
    }

    public DayOfWeekList(List<Integer> values) {
        super(values);
    }

    @Override
    public int min() {
        return 0;
    }

    @Override
    public int max() {
        return 59;
    }

    @Override
    public boolean check(int dayOfMonth, int month, int _dayOfWeek, int year) {
        return check(_dayOfWeek);
    }
}
