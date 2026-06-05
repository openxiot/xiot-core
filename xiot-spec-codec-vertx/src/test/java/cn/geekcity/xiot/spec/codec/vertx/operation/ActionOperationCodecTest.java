package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.operation.ActionOperation;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;

public class ActionOperationCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/operation/action/request");
        decodeResult("/operation/action/response");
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
        System.out.println("decodeRequests: " + file.getAbsolutePath());

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        JsonArray array = object.getJsonArray("actions", new JsonArray());
        List<ActionOperation> actions = array.stream()
                .filter(x -> x instanceof JsonObject)
                .map(ActionOperationCodec.QUERY::decode)
                .collect(Collectors.toList());

        List<JsonObject> a = actions.stream()
                .map(ActionOperationCodec.QUERY::encode)
                .collect(Collectors.toList());
        JsonObject newObject = new JsonObject().put("actions", a);

        assertEquals(object, newObject);
    }

    private void decodeResults(File file) throws IOException {
        System.out.println("decodeResults: " + file.getAbsolutePath());

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        JsonArray array = object.getJsonArray("actions", new JsonArray());
        List<ActionOperation> actions = array.stream()
                .filter(x -> x instanceof JsonObject)
                .map(ActionOperationCodec.RESULT::decode)
                .collect(Collectors.toList());

        List<JsonObject> a = actions.stream()
                .map(ActionOperationCodec.RESULT::encode)
                .collect(Collectors.toList());
        JsonObject newObject = new JsonObject().put("actions", a);

        assertEquals(object, newObject);
    }
}