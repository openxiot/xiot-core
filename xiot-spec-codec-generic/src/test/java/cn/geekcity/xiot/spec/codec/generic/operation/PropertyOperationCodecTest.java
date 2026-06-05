package cn.geekcity.xiot.spec.codec.generic.operation;

import cn.geekcity.xiot.spec.operation.PropertyOperation;
import org.json.JSONObject;
import org.junit.Test;
import org.skyscreamer.jsonassert.JSONCompare;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.skyscreamer.jsonassert.JSONCompareResult;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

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
            this.decodeGetPropertiesRequest(file);
        }
    }

    private void decodeGetPropertiesResults(String resource) throws URISyntaxException, IOException {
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
            this.decodeGetPropertiesResult(file);
        }
    }

    private void decodeSetPropertiesRequests(String resource) throws URISyntaxException, IOException {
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
            this.decodeSetPropertiesRequest(file);
        }
    }

    private void decodeSetPropertiesResults(String resource) throws URISyntaxException, IOException {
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
            this.decodeSetPropertiesResult(file);
        }
    }

    private void decodeNotifyPropertiesRequests(String resource) throws URISyntaxException, IOException {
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
            this.decodeNotifyPropertiesRequest(file);
        }
    }

    private void decodeNotifyPropertiesResults(String resource) throws URISyntaxException, IOException {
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
            this.decodeNotifyPropertiesResult(file);
        }
    }

    private void decodeGetPropertiesRequest(File file) throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Get.QUERY.decode(object.optJSONArray("properties"));
        JSONObject newObject = new JSONObject().put("properties", PropertyOperationCodec.Get.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeGetPropertiesResult(File file) throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Get.RESULT.decode(object.optJSONArray("properties"));
        JSONObject newObject = new JSONObject().put("properties", PropertyOperationCodec.Get.RESULT.encode(list));

        JSONCompareResult result = JSONCompare.compareJSON(object.toString(), newObject.toString(), JSONCompareMode.NON_EXTENSIBLE);
        if (result.failed()) {
            System.out.println("old => " + object);
            System.out.println("new => " + newObject);
            System.out.println("result: " + result);
            System.out.println("message: " + result.getMessage());
        }

        assertTrue(result.passed());
    }

    private void decodeSetPropertiesRequest(File file) throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Set.QUERY.decode(object.optJSONArray("properties"));
        JSONObject newObject = new JSONObject().put("properties", PropertyOperationCodec.Set.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeNotifyPropertiesRequest(File file) throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Notify.QUERY.decode(object.optJSONArray("properties"));
        JSONObject newObject = new JSONObject().put("properties", PropertyOperationCodec.Notify.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeSetPropertiesResult(File file) throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Set.RESULT.decode(object.optJSONArray("properties"));
        JSONObject newObject = new JSONObject().put("properties", PropertyOperationCodec.Set.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeNotifyPropertiesResult(File file) throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Notify.RESULT.decode(object.optJSONArray("properties"));
        JSONObject newObject = new JSONObject().put("properties", PropertyOperationCodec.Notify.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }
}