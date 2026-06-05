package cn.geekcity.xiot.spec.time.between;

public class Time {

    private int hours;
    private int minutes;

    public static Time of(String now) {
        String[] a = now.split(":");
        if (a.length != 2) {
            throw new IllegalArgumentException("invalid value: " + now);
        }

        return new Time(Integer.parseInt(a[0].trim()), Integer.parseInt(a[1].trim()));
    }

    public Time(int hours, int minutes) {
        this.hours(hours);
        this.minutes(minutes);
    }

    public int hours() {
        return hours;
    }

    public Time hours(int hours) {
        if (hours < 0 || hours > 23) {
            throw new IllegalArgumentException("invalid value: " + hours);
        }

        this.hours = hours;
        return this;
    }

    public int minutes() {
        return minutes;
    }

    public Time minutes(int minutes) {
        if (minutes < 0 || minutes > 59) {
            throw new IllegalArgumentException("invalid value: " + minutes);
        }

        this.minutes = minutes;
        return this;
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d", hours, minutes);
    }
}
