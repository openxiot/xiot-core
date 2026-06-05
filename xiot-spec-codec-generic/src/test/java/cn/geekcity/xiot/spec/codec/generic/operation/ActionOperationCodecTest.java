package cn.geekcity.xiot.spec.codec.generic.operation;

import cn.geekcity.xiot.spec.operation.ActionOperation;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ActionOperationCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequests("/operation/action/request");
        decodeResponses("/operation/action/response");
    }

    private void decodeRequests(String resource) throws URISyntaxException, IOException {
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
            this.decodeRequest(file);
        }
    }

    private void decodeRequest(File file) throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        List<ActionOperation> list = ActionOperationCodec.QUERY.decode(object.optJSONArray("actions"));
        JSONObject newObject = new JSONObject().put("actions", ActionOperationCodec.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeResponses(String resource) throws URISyntaxException, IOException {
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
            this.decodeResponse(file);
        }
    }

    private void decodeResponse(File file) throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        List<ActionOperation> list = ActionOperationCodec.RESULT.decode(object.optJSONArray("actions"));
        JSONObject newObject = new JSONObject().put("actions", ActionOperationCodec.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }
}