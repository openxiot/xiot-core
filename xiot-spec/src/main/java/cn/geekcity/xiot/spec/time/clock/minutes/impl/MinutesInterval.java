package cn.geekcity.xiot.spec.time.clock.minutes.impl;

import cn.geekcity.xiot.spec.time.cron.CronFieldInterval;

/**
 * / : 表示间隔时间触发(开始时间/时间间隔)。例如在Minutes域使用 5/10，就表示从第5分钟开始，每隔10分钟触发一次。
 */
public class MinutesInterval extends CronFieldInterval {

    public static MinutesInterval of(String start, String interval) {
        return new MinutesInterval(
                Integer.parseInt(start),
                Integer.parseInt(interval)
        );
    }

    public MinutesInterval(int start, int interval) {
        super(start, interval);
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
