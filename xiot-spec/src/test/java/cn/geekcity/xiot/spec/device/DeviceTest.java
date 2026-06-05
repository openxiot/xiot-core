package cn.geekcity.xiot.spec.device;

import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.where.Somewhere;
import org.junit.Assert;
import org.junit.Test;

public class DeviceTest {

    @Test
    public void test1() {
        String did1 = "add";
        String did2 = "add";

        Summary summary1 = new Summary("urn:xiot-spec:device:switch:00000001:a:b:1");
        Summary summary2 = new Summary("urn:xiot-spec:device:switch:00000001:a:b:1");

        Somewhere somewhere1 = new Somewhere(null, "space2", 2);
        Somewhere somewhere2 = new Somewhere(null, "space2", 2);

        Device device1 = new Device(did1, null, summary1, somewhere1);
        Device device2 = new Device(did2, null, summary2, somewhere2);

        Assert.assertEquals(device1, device2);
    }
}
