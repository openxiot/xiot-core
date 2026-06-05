package cn.geekcity.xiot.spec.codec.vertx.oauth2;

import cn.geekcity.xiot.spec.oauth2.Oauth2Configuration;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class Oauth2ConfigurationCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/oauth2");
    }

    private void decode(String resource) throws IOException {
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
        System.out.println("check: " + file.getAbsolutePath());

        if (file.isDirectory()) {
            return;
        }

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        Oauth2Configuration config = Oauth2ConfigurationCodec.decode(object);
        JsonObject newObject = Oauth2ConfigurationCodec.encode(config);
        assertEquals(object, newObject);
    }
}
