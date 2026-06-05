package cn.geekcity.xiot.spec.time.clock.minutes.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldRange;

/**
 * - : 表示范围。比如Minutes域使用 10-20，就表示从10分钟到20分钟每分钟都会触发一次。
 */
public class MinutesRange extends CronFieldRange {

    public static MinutesRange of(String start, String end) {
        return new MinutesRange(
                Integer.parseInt(start),
                Integer.parseInt(end)
        );
    }

    public MinutesRange(int start, int end) {
        super(start, end);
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
