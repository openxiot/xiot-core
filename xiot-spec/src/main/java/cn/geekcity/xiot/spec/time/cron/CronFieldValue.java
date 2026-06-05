package cn.geekcity.xiot.spec.time.cron;

public abstract class CronFieldValue implements CronField {

    private int value;

    public CronFieldValue(int value) {
        this.value = value;

        if (this.value < min() || this.value > max()) {
            throw new IllegalArgumentException("invalid value: " + value);
        }
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean check(int value) {
        return this.value == value;
    }

    public int value() {
        return value;
    }

    public void value(int value) {
        this.value = value;
    }
}
