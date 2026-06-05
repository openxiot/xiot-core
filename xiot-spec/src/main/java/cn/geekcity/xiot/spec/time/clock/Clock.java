package cn.geekcity.xiot.spec.time.clock;

import cn.geekcity.xiot.spec.time.clock.minutes.MinutesFactory;
import cn.geekcity.xiot.spec.time.clock.seconds.SecondsFactory;
import cn.geekcity.xiot.spec.time.clock.hours.HoursFactory;
import cn.geekcity.xiot.spec.time.clock.hours.impl.HoursValue;
import cn.geekcity.xiot.spec.time.clock.minutes.impl.MinutesValue;
import cn.geekcity.xiot.spec.time.clock.seconds.impl.SecondsValue;
import cn.geekcity.xiot.spec.time.cron.CronField;

public class Clock {

    public static Clock of(String value) {
        String[] a = value.split(" ");
        if (a.length == 3) {
            return new Clock(a[0], a[1], a[2]);
        }

        throw new IllegalArgumentException("invalid value: " + value);
    }

    private CronField seconds;
    private CronField minutes;
    private CronField hours;

    public Clock(String f1, String f2, String f3) {
        this(
                SecondsFactory.create(f1.trim()),
                MinutesFactory.create(f2.trim()),
                HoursFactory.create(f3.trim())
        );
    }

    public Clock(int seconds, int minutes, int hours) {
        this(new SecondsValue(seconds), new MinutesValue(minutes), new HoursValue(hours));
    }

    public Clock(CronField seconds, CronField minutes, CronField hours) {
        this.seconds = seconds;
        this.minutes = minutes;
        this.hours = hours;
    }

    public CronField seconds() {
        return seconds;
    }

    public void seconds(CronField seconds) {
        this.seconds = seconds;
    }

    public CronField minutes() {
        return minutes;
    }

    public void minutes(CronField minutes) {
        this.minutes = minutes;
    }

    public CronField hours() {
        return hours;
    }

    public void hours(CronField hours) {
        this.hours = hours;
    }

    public boolean check(int seconds, int minutes, int hours) {
        if (!this.seconds.check(seconds)) {
            return false;
        }

        if (!this.minutes.check(minutes)) {
            return false;
        }

        if (!this.hours.check(hours)) {
            return false;
        }

        return true;
    }

    @Override
    public String toString() {
        return String.format("%s %s %s", seconds, minutes, hours);
    }
}
