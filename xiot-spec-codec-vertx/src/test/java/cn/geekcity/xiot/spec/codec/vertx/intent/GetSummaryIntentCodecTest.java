package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.intent.GetSummaryIntent;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class GetSummaryIntentCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/intent/get-summary/request");
        decodeResult("/intent/get-summary/response");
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
            this.decodeRequests(file);
        }
    }

    private void decodeResult(String resource) throws URISyntaxException, IOException {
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
            this.decodeResults(file);
        }
    }

    private void decodeRequests(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        JsonArray array = object.getJsonArray("devices", new JsonArray());
        List<GetSummaryIntent> intents = GetSummaryIntentCodec.Query.decode(array);
        JsonArray newArray = GetSummaryIntentCodec.Query.encode(intents);
        JsonObject newObject = new JsonObject().put("devices", newArray);

        assertEquals(object, newObject);
    }

    private void decodeResults(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        JsonArray array = object.getJsonArray("devices", new JsonArray());
        List<GetSummaryIntent> intents = GetSummaryIntentCodec.Result.decode(array);
        JsonArray newArray = GetSummaryIntentCodec.Result.encode(intents);
        JsonObject newObject = new JsonObject().put("devices", newArray);

        assertEquals(object, newObject);
    }
}