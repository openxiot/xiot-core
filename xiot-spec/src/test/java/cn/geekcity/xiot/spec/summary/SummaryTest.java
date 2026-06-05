package cn.geekcity.xiot.spec.summary;

import org.junit.Assert;
import org.junit.Test;

public class SummaryTest {

    @Test
    public void test1() {
        Summary s = new Summary();
        s.lastOffline(0);
    }

    @Test
    public void test2() {
        String time = "2024-07-12 15:42:33";

        Summary s = new Summary();
        s.lastOffline(time);

        Assert.assertEquals(time, s.lastOfflineString());
    }

    @Test
    public void test3() {
        String time = "2024-07-12T15:42:33";
        String time1 = "2024-07-12 15:42:33";

        Summary s = new Summary();
        s.lastOffline(time);

        Assert.assertEquals(time1, s.lastOfflineString());
    }
}
