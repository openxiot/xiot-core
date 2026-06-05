package cn.geekcity.xiot.spec.time.between;

public class Between {

    private Time starting;
    private Time end;

    public static Between of(String now) {
        String[] a = now.split("-");
        if (a.length != 2) {
            throw new IllegalArgumentException("invalid value: " + now);
        }

        return new Between(a[0], a[1]);
    }

    public Between(String starting, String end) {
        this(Time.of(starting), Time.of(end));
    }

    public Between(Time starting, Time end) {
        this.starting = starting;
        this.end = end;
    }

    public Time start() {
        return starting;
    }

    public Between start(Time start) {
        this.starting = start;
        return this;
    }

    public Time end() {
        return end;
    }

    public Between end(Time end) {
        this.end = end;
        return this;
    }

    public boolean validate(int secondsOnDay) {
        int a = starting.hours() * 60 + starting.minutes();
        int b = end.hours() * 60 + end.minutes();
        int _24 = 24 * 60;

        if (a < b) {
            return ((a <= secondsOnDay) && (secondsOnDay <= b));
        }

        return (((a <= secondsOnDay) && (secondsOnDay <= _24)) || (0 <= secondsOnDay && secondsOnDay <= b));
    }

    @Override
    public String toString() {
        return String.format("%s - %s", starting.toString(), end.toString());
    }
}
