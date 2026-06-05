package cn.geekcity.xiot.spec.time.day.custom.month.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldList;

import java.util.ArrayList;
import java.util.List;

public class MonthList extends CronFieldList {

    public static MonthList of(String[] values) {
        List<Integer> list = new ArrayList<>();

        for (String value : values) {
            list.add(Integer.parseInt(value));
        }

        return new MonthList(list);
    }

    public MonthList(List<Integer> values) {
        super(values);
    }

    @Override
    public int min() {
        return 1;
    }

    @Override
    public int max() {
        return 12;
    }
}
