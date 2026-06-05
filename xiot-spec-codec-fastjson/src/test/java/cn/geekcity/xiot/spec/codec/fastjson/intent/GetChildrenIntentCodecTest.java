package cn.geekcity.xiot.spec.codec.fastjson.intent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.intent.GetChildrenIntent;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.fail;

public class GetChildrenIntentCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/intent/get-children/request");
        decodeResult("/intent/get-children/response");
    }

    private void decodeRequest(String resource) throws URISyntaxException, IOException {
        File folder = FileUtil.getFile(resource);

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
        File folder = FileUtil.getFile(resource);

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
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        JSONArray array = object.getJSONArray("devices");
        List<GetChildrenIntent> intents = GetChildrenIntentCodec.Query.decode(array);
        JSONArray newArray = GetChildrenIntentCodec.Query.encode(intents);
        JSONObject newObject = new JSONObject().fluentPut("devices", newArray);

        if (! object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();
            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }

    private void decodeResults(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));

        JSONArray array = object.getJSONArray("devices");
        List<GetChildrenIntent> intents = GetChildrenIntentCodec.Result.decode(array);
        JSONArray newArray = GetChildrenIntentCodec.Result.encode(intents);
        JSONObject newObject = new JSONObject().fluentPut("devices", newArray);

        if (! object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();
            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }
}