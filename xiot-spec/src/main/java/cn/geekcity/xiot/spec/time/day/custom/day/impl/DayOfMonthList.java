package cn.geekcity.xiot.spec.time.day.custom.day.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldList;
import cn.geekcity.xiot.spec.time.day.custom.day.DayOfMonth;

import java.util.ArrayList;
import java.util.List;

public class DayOfMonthList extends CronFieldList implements DayOfMonth {

    public static DayOfMonthList of(String[] values) {
        List<Integer> list = new ArrayList<>();

        for (String value : values) {
            list.add(Integer.parseInt(value));
        }

        return new DayOfMonthList(list);
    }

    public DayOfMonthList(List<Integer> values) {
        super(values);
    }

    @Override
    public int min() {
        return 1;
    }

    @Override
    public int max() {
        return 31;
    }

    @Override
    public boolean check(int day, int month, int year) {
        return check(day);
    }
}
