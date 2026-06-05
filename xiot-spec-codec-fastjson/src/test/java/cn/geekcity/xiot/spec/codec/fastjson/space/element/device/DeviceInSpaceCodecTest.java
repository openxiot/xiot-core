package cn.geekcity.xiot.spec.codec.fastjson.space.element.device;

import cn.geekcity.xiot.spec.space.element.device.DeviceInSpace;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class DeviceInSpaceCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/space/element/device");
    }

    private void decode(String resource) throws IOException {
        System.out.println("test: " + resource);

        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File file = new File(homePath);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        File[] list = file.listFiles();
        if (list != null) {
            for (File f : list) {
                decode(f);
            }
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("test: " + file.getName());

        if (file.isDirectory()) {
            return;
        }

        test(file);
    }

    private void test(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));
        DeviceInSpace x = DeviceInSpaceCodec.decode(object);
        JSONObject newObject = DeviceInSpaceCodec.encode(x);

        if (! object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();

            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }
}