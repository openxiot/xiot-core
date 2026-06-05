package cn.geekcity.xiot.spec.codec.vertx.c2c;

import cn.geekcity.xiot.spec.c2c.CloudConfig;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class CloudConfigCodecTest {
    @Test
    public void test() throws IOException {
        decodeRequest("/c2c/cloudconfig");
    }

    private void decodeRequest(String resource) throws IOException {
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

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        CloudConfig item = CloudConfigCodec.decode(object);
        JsonObject newObject = CloudConfigCodec.encode(item);
        assertEquals(object, newObject);
    }
}
