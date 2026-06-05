package cn.geekcity.xiot.spec.time.cron;

/**
 * 表示间隔时间触发(开始时间/时间间隔)。例如在Minutes域使用 5/10，就表示从第5分钟开始，每隔10分钟触发一次。
 */
public abstract class CronFieldInterval implements CronField {

    private int start;
    private int interval;

    public CronFieldInterval(int start, int interval) {
        this.start = start;
        this.interval = interval;

        if (this.start < min() || this.start > max()) {
            throw new IllegalArgumentException("invalid value: " + start);
        }

        if (this.interval < min() || this.interval > max()) {
            throw new IllegalArgumentException("invalid value: " + start);
        }
    }

    @Override
    public String toString() {
        return start + "/" + interval;
    }

    @Override
    public boolean check(int value) {
        return ((value - start) % interval) == 0;
    }

    public int start() {
        return start;
    }

    public void start(int start) {
        this.start = start;
    }

    public int interval() {
        return interval;
    }

    public void interval(int interval) {
        this.interval = interval;
    }
}
