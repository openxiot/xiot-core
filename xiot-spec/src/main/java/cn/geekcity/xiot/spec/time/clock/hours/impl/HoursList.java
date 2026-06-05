package cn.geekcity.xiot.spec.time.clock.hours.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldList;

import java.util.ArrayList;
import java.util.List;

public class HoursList extends CronFieldList {

    public static HoursList of(String[] values) {
        List<Integer> list = new ArrayList<>();

        for (String value : values) {
            list.add(Integer.parseInt(value));
        }

        return new HoursList(list);
    }

    public HoursList(List<Integer> values) {
        super(values);
    }

    @Override
    public int min() {
        return 0;
    }

    @Override
    public int max() {
        return 23;
    }
}
