package cn.geekcity.xiot.spec.codec.vertx.image;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.image.DeviceImage;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.operation.ArgumentOperation;
import cn.geekcity.xiot.spec.summary.Summary;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class DeviceImageCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        File[] okFiles = getFiles("/image/children");
        File[] errorFiles = getFiles("/image/error");
        System.out.println("----start correct testing: ");
        for (File file : okFiles) {
            JsonArray childrenArr = new JsonArray(new String(Files.readAllBytes(file.toPath())));
            List<DeviceImage> children = parseChildren(childrenArr);
            System.out.println("test " + file.getName() + ":");
            doTestOk(getRoot(), children, childrenArr);
        }

        System.out.println("----start error testing: ");
        for (File file : errorFiles) {
            JsonObject error = new JsonObject(new String(Files.readAllBytes(file.toPath())));
            JsonArray input = error.getJsonArray("input");
            JsonArray output = error.getJsonArray("output");
            List<DeviceImage> children = parseChildren(input);
            System.out.println("test " + file.getName() + ":");
            doTestError(getRoot(), children, output);
        }
    }

    private JsonArray sortChildren(JsonArray array) {
        return new JsonArray(array.stream().map(x -> (JsonObject) x).sorted(Comparator.comparing(o -> o.getString("did"))).collect(Collectors.toList()));
    }

    private DeviceImage getRoot() throws URISyntaxException, IOException {
        File file = getFile("/image/urn_homekit-spec_device_lightbulb_00000005_test-product1_1243_1.json");
        JsonObject root = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        DeviceImage instance = DeviceImageCodec.decode(root.getJsonObject("instance"));
        return instance.did(root.getString("did"));
    }

    private List<DeviceImage> parseChildren(JsonArray children) {
        if (children == null) {
            return null;
        }

        return children.stream().filter(x -> x instanceof JsonObject)
                .map(x -> new DeviceImage(new DeviceType("urn:xxx-spec:device:switch:00000000:a:b:1"))
                        .summary(new Summary()
                                .parentId(((JsonObject) x).getString("parentId")))
                        .did(((JsonObject) x).getString("did")))
                .collect(Collectors.toList());
    }

    private void doTestOk(DeviceImage root, List<DeviceImage> children, JsonArray origin) {
        root.add(children);
        JsonArray arr = new JsonArray();
        foreachChildren(root, arr);
        Assert.assertEquals(sortChildren(origin), sortChildren(arr));
    }

    private void foreachChildren(DeviceImage root, JsonArray children) {
        root.children().forEach((key, value) -> {
            children.add(new JsonObject().put("did", value.did()).put("parentId", root.did()));

            if (value.children().isEmpty()) {
                return;
            }

            foreachChildren(value, children);
        });
    }

    private void doTestError(DeviceImage root, List<DeviceImage> children, JsonArray origin) {
            root.add(children);
            JsonArray childrenArr = new JsonArray();
            foreachChildren(root, childrenArr);
            Assert.assertEquals(sortChildren(origin), sortChildren(childrenArr));
    }

    private File[] getFiles(String resource) throws URISyntaxException, IOException {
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

        return files;
    }

    private File getFile(String resource) throws URISyntaxException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File folder = new File(homePath);
        return folder;
    }

    @Test
    public void test1() throws URISyntaxException, IOException {
        File file = getFile("/image/1.json");
        JsonObject oldJson = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        DeviceImage instance = DeviceImageCodec.decode(oldJson);
        instance.did("ddd");
        ActionOperation action = new ActionOperation("ddd", 4, 1);
        action.in(Collections.singletonList(new ArgumentOperation(1, "6c7a5523a10483f72bjrt6@tuya")));
        instance.tryInvoke(action);
//        JsonObject newJson = DeviceImageCodec.encode(instance);
//        Assert.assertEquals(oldJson.getJsonObject("instance"), newJson);
        System.out.println(action.status());
    }

    @Test
    public void test2() throws URISyntaxException, IOException {
        File file = getFile("/image/urn_ke-spec_device_gateway_00000004_tuya_xh-p4_1.json");
        JsonObject oldJson = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        DeviceImage instance = DeviceImageCodec.decode(oldJson).did("123");

        List<ActionOperation> list = new ArrayList<>();
        ArrayList<ArgumentOperation> args = new ArrayList<>();
        args.add(new ArgumentOperation(1, Collections.singletonList("6c7be98aa4c2c0e233duoq@tuya")));
        list.add(new ActionOperation("123", 4, 1).in(args));

        instance.tryInvoke(list);
        System.out.println(list.get(0).status());
        System.out.println(list.get(0).description());
    }
}
