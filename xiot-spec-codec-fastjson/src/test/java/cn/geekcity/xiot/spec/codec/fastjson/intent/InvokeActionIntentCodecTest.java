//package com.ke.xiot.spec.codec.fastjson.intent;
//
//import com.alibaba.fastjson.JSONArray;
//import com.alibaba.fastjson.JSONObject;
//import com.ke.xiot.spec.intent.OperationIntent;
//import com.ke.xiot.spec.operation.ActionOperation;
//import org.junit.Test;
//
//import java.io.File;
//import java.io.IOException;
//import java.net.URISyntaxException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.List;
//
//import static org.junit.Assert.fail;
//
//public class InvokeActionIntentCodecTest {
//
//    @Test
//    public void test() throws URISyntaxException, IOException {
//        decodeRequest("/intent/invoke-action/request");
//        decodeResult("/intent/invoke-action/response");
//    }
//
//    private void decodeRequest(String resource) throws URISyntaxException, IOException {
//        Path path = Paths.get(getClass().getResource(resource).toURI());
//        File folder = path.toFile();
//
//        if (folder.isFile()) {
//            throw new IOException("resource is not folder: " + resource);
//        }
//
//        File[] files = folder.listFiles();
//        if (files == null) {
//            throw new IOException("folder not contains files: " + resource);
//        }
//
//        for (File file : files) {
//            this.decodeRequests(file);
//        }
//    }
//
//    private void decodeResult(String resource) throws URISyntaxException, IOException {
//        Path path = Paths.get(getClass().getResource(resource).toURI());
//        File folder = path.toFile();
//
//        if (folder.isFile()) {
//            throw new IOException("resource is not folder: " + resource);
//        }
//
//        File[] files = folder.listFiles();
//        if (files == null) {
//            throw new IOException("folder not contains files: " + resource);
//        }
//
//        for (File file : files) {
//            this.decodeResults(file);
//        }
//    }
//
//    private void decodeRequests(File file) throws IOException {
//        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
//
//        JSONArray array = object.optJSONArray("devices");
//        List<OperationIntent<ActionOperation>> intents = InvokeActionIntentCodec.Query.decode(array);
//        JSONArray newArray = InvokeActionIntentCodec.Query.encode(intents);
//        JSONObject newObject = new JSONObject().put("devices", newArray);
//
//        if (! object.similar(newObject)) {
//            String s1 = object.toString();
//            String s2 = newObject.toString();
//            if (! s1.equals(s2)) {
//                System.out.println("    check failed: " + file.getName());
//                System.out.println("    old => " + s1);
//                System.out.println("    new => " + s2);
//                fail();
//            }
//        }
//    }
//
//    private void decodeResults(File file) throws IOException {
//        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
//
//        JSONArray array = object.optJSONArray("devices");
//        List<OperationIntent<ActionOperation>> intents = InvokeActionIntentCodec.Result.decode(array);
//        JSONArray newArray = InvokeActionIntentCodec.Result.encode(intents);
//        JSONObject newObject = new JSONObject().put("devices", newArray);
//
//        if (! object.similar(newObject)) {
//            String s1 = object.toString();
//            String s2 = newObject.toString();
//            if (! s1.equals(s2)) {
//                System.out.println("    check failed: " + file.getName());
//                System.out.println("    old => " + s1);
//                System.out.println("    new => " + s2);
//                fail();
//            }
//        }
//    }
//}