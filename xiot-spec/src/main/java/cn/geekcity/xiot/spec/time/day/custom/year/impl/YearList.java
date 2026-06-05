package cn.geekcity.xiot.spec.time.day.custom.year.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldList;

import java.util.ArrayList;
import java.util.List;

public class YearList extends CronFieldList {

    public static YearList of(String[] values) {
        List<Integer> list = new ArrayList<>();

        for (String value : values) {
            list.add(Integer.parseInt(value));
        }

        return new YearList(list);
    }

    public YearList(List<Integer> values) {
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
}
