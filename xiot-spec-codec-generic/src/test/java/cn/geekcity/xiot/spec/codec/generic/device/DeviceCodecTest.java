package cn.geekcity.xiot.spec.codec.generic.device;

import cn.geekcity.xiot.spec.device.Device;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class DeviceCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/device");
    }

    private void decodeRequest(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File folder = new File(homePath);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decode(file);
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getAbsolutePath());

        if (file.isDirectory()) {
            return;
        }

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        Device child = DeviceCodec.decode(object);
        JSONObject newObject = DeviceCodec.encode(child);

        if (! object.similar(newObject)) {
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