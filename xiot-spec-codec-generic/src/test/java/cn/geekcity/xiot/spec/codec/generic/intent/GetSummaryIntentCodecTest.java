package cn.geekcity.xiot.spec.codec.generic.intent;

import cn.geekcity.xiot.spec.intent.GetSummaryIntent;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.fail;

public class GetSummaryIntentCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/intent/get-summary/request");
        decodeResult("/intent/get-summary/response");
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
        System.out.println("check: " + file.getAbsolutePath());

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        JSONArray array = object.optJSONArray("devices");
        List<GetSummaryIntent> intents = GetSummaryIntentCodec.Query.decode(array);
        JSONArray newArray = GetSummaryIntentCodec.Query.encode(intents);
        JSONObject newObject = new JSONObject().put("devices", newArray);

        if (! object.similar(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();
            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }    }

    private void decodeResults(File file) throws IOException {
        System.out.println("check: " + file.getAbsolutePath());

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));

        JSONArray array = object.optJSONArray("devices");
        List<GetSummaryIntent> intents = GetSummaryIntentCodec.Result.decode(array);
        JSONArray newArray = GetSummaryIntentCodec.Result.encode(intents);
        JSONObject newObject = new JSONObject().put("devices", newArray);

        if (! object.similar(newObject)) {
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