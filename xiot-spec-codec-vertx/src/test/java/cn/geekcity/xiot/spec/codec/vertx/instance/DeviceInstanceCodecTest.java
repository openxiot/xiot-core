package cn.geekcity.xiot.spec.codec.vertx.instance;

import cn.geekcity.xiot.spec.instance.DeviceInstance;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.Objects;

import static org.junit.Assert.assertEquals;

public class DeviceInstanceCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/instance/device/miot");
        decode("/instance/device/xiot");
        decode("/instance/device/homekit");
        decode("/instance/device/knowin");
        decode("/instance/device/array");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File file = new File(homePath);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        for (File f : Objects.requireNonNull(file.listFiles())) {
            decode(f);
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getName());

        if (file.isDirectory()) {
            throw new IllegalArgumentException("invalid file: " + file.getName());
        }

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        DeviceInstance device = DeviceInstanceCodec.decode(object);
        JsonObject newObject = DeviceInstanceCodec.encode(device);
        assertEquals(object, newObject);
    }
}