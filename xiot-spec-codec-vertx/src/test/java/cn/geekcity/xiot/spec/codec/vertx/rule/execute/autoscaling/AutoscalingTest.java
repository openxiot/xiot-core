package cn.geekcity.xiot.spec.codec.vertx.rule.execute.autoscaling;

import cn.geekcity.xiot.spec.codec.vertx.image.DeviceImageCodec;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.error.IotError;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.rule.execute.autoscaling.Autoscaling;
import cn.geekcity.xiot.spec.xid.PropertyID;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

public class AutoscalingTest {

    @Test
    public void test() throws URISyntaxException, IOException, IotError {
        System.out.println("--- AutoscalingTest ---");

        test(0);    // 0 -> 0
        test(255);  // 255 -> 100
        test(25);   // 25 -> 10
        test(50);   // 50 -> 20
    }

    private void test(int triggerValue) throws IOException, IotError {
        Autoscaling.Context source = new Autoscaling.Context(new Device("aaa"), new PropertyID("aaa", 8, 9), triggerValue);
        Autoscaling.Context sink = new Autoscaling.Context(new Device("bbb"), new PropertyID("bbb", 8, 11));

        Autoscaling autoscaling = new Autoscaling(source, sink);

        autoscaling.source().image(getDeviceImage("/rule/execute/autoscaling/instance/dimmer.json"));
        autoscaling.sink().image(getDeviceImage("/rule/execute/autoscaling/instance/lightbulb.json"));

        System.out.println("" + DeviceImageCodec.encode(autoscaling.source().image()));
        System.out.println("" + DeviceImageCodec.encode(autoscaling.sink().image()));

        autoscaling.compute();

        System.out.println(autoscaling.source().value() + " => " + autoscaling.sink().value());
    }

    private DeviceImage getDeviceImage(String resource) throws IOException {
        File file = getFile(resource);
        JsonObject o = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        return DeviceImageCodec.decode(o);
    }

    private File getFile(String resource) {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        return new File(homePath);
    }
}