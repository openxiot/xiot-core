package cn.geekcity.xiot.spec.time.clock.minutes.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldList;

import java.util.ArrayList;
import java.util.List;

/**
 * , : 表示列出枚举值。比如Minutes域使用1,3，就表示1分钟和3分钟都会触发一次。
 */
public class MinutesList extends CronFieldList {

    public static MinutesList of(String[] values) {
        List<Integer> list = new ArrayList<>();

        for (String value : values) {
            list.add(Integer.parseInt(value));
        }

        return new MinutesList(list);
    }

    public MinutesList(List<Integer> values) {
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
