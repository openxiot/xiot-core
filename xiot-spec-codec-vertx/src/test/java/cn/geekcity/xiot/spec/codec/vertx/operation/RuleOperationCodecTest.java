package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.operation.RuleOperation;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Author zhanghaitao039
 * create 2022/3/8 3:16 下午
 */
public class RuleOperationCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/operation/rule/request");
        decodeResult("/operation/rule/response");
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

        JsonArray array = object.getJsonArray("rules", new JsonArray());
        List<RuleOperation> actions = array.stream()
                .filter(x -> x instanceof String)
                .map(RuleOperationCodec.QUERY::decode)
                .collect(Collectors.toList());

        List<String> a = actions.stream()
                .map(RuleOperationCodec.QUERY::encode)
                .collect(Collectors.toList());
        JsonObject newObject = new JsonObject().put("rules", a);

        Assert.assertEquals(object, newObject);
    }

    private void decodeResults(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        JsonArray array = object.getJsonArray("rules", new JsonArray());
        List<RuleOperation> actions = array.stream()
                .filter(x -> x instanceof JsonObject)
                .map(RuleOperationCodec.RESULT::decode)
                .collect(Collectors.toList());

        List<JsonObject> a = actions.stream()
                .map(RuleOperationCodec.RESULT::encode)
                .collect(Collectors.toList());
        JsonObject newObject = new JsonObject().put("rules", a);

        Assert.assertEquals(object, newObject);
    }
}
