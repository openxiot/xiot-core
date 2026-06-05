package cn.geekcity.xiot.spec.time.cron;

public abstract class CronFieldRange implements CronField {

    private int start;
    private int end;

    public CronFieldRange(int start, int end) {
        this.start = start;
        this.end = end;

        if (this.start < min() || this.start > max()) {
            throw new IllegalArgumentException("invalid value: " + start);
        }

        if (this.end < min() || this.end > max()) {
            throw new IllegalArgumentException("invalid value: " + start);
        }

        if (this.start >= this.end) {
            throw new IllegalArgumentException("invalid value, start must less than end!");
        }
    }

    @Override
    public String toString() {
        return start + "-" + end;
    }

    @Override
    public boolean check(int value) {
        return ((start <= value) && (value <= end));
    }

    public int start() {
        return start;
    }

    public void start(int start) {
        this.start = start;
    }

    public int end() {
        return end;
    }

    public void end(int end) {
        this.end = end;
    }
}
