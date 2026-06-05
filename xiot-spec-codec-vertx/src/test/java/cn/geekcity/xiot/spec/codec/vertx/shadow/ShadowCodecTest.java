package cn.geekcity.xiot.spec.codec.vertx.shadow;

import cn.geekcity.xiot.spec.shadow.Shadow;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ShadowCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/shadow");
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
            throw new IllegalArgumentException("invalid file: " + file.getAbsolutePath());
        }

        JsonObject o = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        JsonArray array = o.getJsonArray("shadows");

        List<Shadow> shadows = ShadowCodec.decode(array);
        JsonArray newArray = ShadowCodec.encode(shadows);

        assertEquals(array, newArray);
    }
}
