package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.operation.ActionOperation;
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
        File folder = FileUtil.getFile(resource);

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
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        List<ActionOperation> list = ActionOperationCodec.QUERY.decode(object.getJSONArray("actions"));
        JSONObject newObject = new JSONObject().fluentPut("actions", ActionOperationCodec.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeResponses(String resource) throws URISyntaxException, IOException {
        File folder = FileUtil.getFile(resource);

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
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        List<ActionOperation> list = ActionOperationCodec.RESULT.decode(object.getJSONArray("actions"));
        JSONObject newObject = new JSONObject().fluentPut("actions", ActionOperationCodec.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }
}