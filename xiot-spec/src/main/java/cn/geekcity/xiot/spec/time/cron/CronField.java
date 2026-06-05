package cn.geekcity.xiot.spec.time.cron;

public interface CronField {

    boolean check(int value);

    int min();

    int max();
}
