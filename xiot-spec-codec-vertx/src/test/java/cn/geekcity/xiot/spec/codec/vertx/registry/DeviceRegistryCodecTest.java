package cn.geekcity.xiot.spec.codec.vertx.registry;

import cn.geekcity.xiot.spec.registry.DeviceRegistry;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class DeviceRegistryCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/registry");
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
        decode(object);
    }

    private void decode(JsonObject object) {
        DeviceRegistry p = DeviceRegistryCodec.decode(object);
        JsonObject newObject = DeviceRegistryCodec.encode(p);
        assertEquals(object, newObject);
    }
}