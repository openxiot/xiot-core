package cn.geekcity.xiot.spec.codec.generic.definition;

import cn.geekcity.xiot.spec.definition.DeviceDefinition;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class DeviceDefinitionCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/definition/devices/miot");
        decode("/definition/devices/homekit");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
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
        System.out.println("check: " + file.getName());

        if (file.isDirectory()) {
            throw new IllegalArgumentException("invalid file: " + file.getName());
        }

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        DeviceDefinition definition = DeviceDefinitionCodec.decode(object);
        JSONObject newObject = DeviceDefinitionCodec.encode(definition);

        assertEquals(object.toString(), newObject.toString());
    }
}