package cn.geekcity.xiot.spec.codec.vertx.summary;

import cn.geekcity.xiot.spec.summary.Summary;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class SummaryCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/summary");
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

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        JsonArray array = object.getJsonArray("summaries", new JsonArray());
        for (Object o : array) {
            if (o instanceof JsonObject) {
                decode((JsonObject)o);
            }
        }
    }

    private void decode(JsonObject object) {
        Summary s = SummaryCodec.decode(object);
        JsonObject newObject = SummaryCodec.encode(s);
        assertEquals(object, newObject);
    }
}