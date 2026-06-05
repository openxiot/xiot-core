package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.operation.PropertyOperation;
import io.vertx.core.json.JsonObject;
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
        decodeNotifyPropertiesResponses("/operation/property/notify/response");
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

    private void decodeNotifyPropertiesResponses(String resource) throws URISyntaxException, IOException {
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
            this.decodeNotifyPropertiesResponse(file);
        }
    }

    private void decodeGetPropertiesRequest(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Get.QUERY.decode(object.getJsonArray("properties", null));
        JsonObject newObject = new JsonObject().put("properties", PropertyOperationCodec.Get.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeGetPropertiesResult(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        System.out.println("decodeGetPropertiesResult: "  + file.getName());
        System.out.println("old => " + object.encodePrettily());

        List<PropertyOperation> list = PropertyOperationCodec.Get.RESULT.decode(object.getJsonArray("properties", null));
        JsonObject newObject = new JsonObject().put("properties", PropertyOperationCodec.Get.RESULT.encode(list));

        System.out.println("new => " + newObject.encodePrettily());

        assertEquals(object, newObject);

//        PropertyOperation p = new PropertyOperation("x", 1, 2);
//        p.value("hello", 13, true, "world");
//        System.out.println("ssss => " + PropertyOperationCodec.Get.RESULT.encode(p).encodePrettily());
//
//        if (p.value() instanceof List<?>) {
//            List<?> values = (List<?>) p.value();
//            for (Object value : values) {
//                System.out.println("v: " + value.toString());
//            }
//        }
    }

    private void decodeSetPropertiesRequest(File file) throws IOException {
        System.out.println("decodeSetPropertiesRequest: "  + file.getName());

        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Set.QUERY.decode(object.getJsonArray("properties", null));
        JsonObject newObject = new JsonObject().put("properties", PropertyOperationCodec.Set.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeSetPropertiesResult(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Set.RESULT.decode(object.getJsonArray("properties", null));
        JsonObject newObject = new JsonObject().put("properties", PropertyOperationCodec.Set.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeNotifyPropertiesRequest(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Notify.QUERY.decode(object.getJsonArray("properties", null));
        JsonObject newObject = new JsonObject().put("properties", PropertyOperationCodec.Notify.QUERY.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }

    private void decodeNotifyPropertiesResponse(File file) throws IOException {
        JsonObject object = new JsonObject(new String(Files.readAllBytes(file.toPath())));

        List<PropertyOperation> list = PropertyOperationCodec.Notify.RESULT.decode(object.getJsonArray("properties", null));
        JsonObject newObject = new JsonObject().put("properties", PropertyOperationCodec.Notify.RESULT.encode(list));

        assertEquals(object.toString(), newObject.toString());
    }
}