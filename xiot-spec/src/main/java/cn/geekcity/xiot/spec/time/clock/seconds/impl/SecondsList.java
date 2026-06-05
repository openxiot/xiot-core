package cn.geekcity.xiot.spec.time.clock.seconds.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldList;

import java.util.ArrayList;
import java.util.List;

public class SecondsList extends CronFieldList {

    public static SecondsList of(String[] values) {
        List<Integer> list = new ArrayList<>();

        for (String value : values) {
            list.add(Integer.parseInt(value));
        }

        return new SecondsList(list);
    }

    public SecondsList(List<Integer> values) {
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
