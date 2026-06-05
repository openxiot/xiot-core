package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class PropertyOperationCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeGetPropertiesRequests("/operation/property/get/request");
        decodeGetPropertiesResults("/operation/property/get/response");
        decodeSetPropertiesRequests("/operation/property/set/request");
        decodeSetPropertiesResults("/operation/property/set/response");
        decodeNotifyPropertiesRequests("/operation/property/notify/request");
        decodeNotifyPropertiesResults("/operation/property/notify/response");
    }

    private void decodeGetPropertiesRequests(String resource) throws URISyntaxException, IOException {
        File folder = FileUtil.getFile(resource);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decodeGetPropertiesRequest(file);
        }
    }

    private void decodeGetPropertiesResults(String resource) throws URISyntaxException, IOException {
        File folder = FileUtil.getFile(resource);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decodeGetPropertiesResult(file);
        }
    }

    private void decodeSetPropertiesRequests(String resource) throws URISyntaxException, IOException {
        File folder = FileUtil.getFile(resource);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decodeSetPropertiesRequest(file);
        }
    }

    private void decodeSetPropertiesResults(String resource) throws URISyntaxException, IOException {
        File folder = FileUtil.getFile(resource);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decodeSetPropertiesResult(file);
        }
    }

    private void decodeNotifyPropertiesRequests(String resource) throws URISyntaxException, IOException {
        File folder = FileUtil.getFile(resource);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decodeNotifyPropertiesRequest(file);
        }
    }

    private void decodeNotifyPropertiesResults(String resource) throws URISyntaxException, IOException {
        File folder = FileUtil.getFile(resource);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decodeNotifyPropertiesResult(file);
        }
    }

    private void decodeGetPropertiesRequest(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Get.QUERY.decode(object.getJSONArray("properties"));
        JSONObject newObject = new JSONObject().fluentPut("properties", PropertyOperationCodec.Get.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeGetPropertiesResult(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Get.RESULT.decode(object.getJSONArray("properties"));
        JSONObject newObject = new JSONObject().fluentPut("properties", PropertyOperationCodec.Get.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeSetPropertiesRequest(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Set.QUERY.decode(object.getJSONArray("properties"));
        JSONObject newObject = new JSONObject().fluentPut("properties", PropertyOperationCodec.Set.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeSetPropertiesResult(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Set.RESULT.decode(object.getJSONArray("properties"));
        JSONObject newObject = new JSONObject().fluentPut("properties", PropertyOperationCodec.Set.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeNotifyPropertiesRequest(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Notify.QUERY.decode(object.getJSONArray("properties"));
        JSONObject newObject = new JSONObject().fluentPut("properties", PropertyOperationCodec.Notify.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeNotifyPropertiesResult(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Notify.RESULT.decode(object.getJSONArray("properties"));
        JSONObject newObject = new JSONObject().fluentPut("properties", PropertyOperationCodec.Notify.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }
}