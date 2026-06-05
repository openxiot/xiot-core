package cn.geekcity.xiot.spec.codec.generic.summary;

import cn.geekcity.xiot.spec.summary.Summary;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class SummaryCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/summary");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File file = new File(homePath);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        File[] list = file.listFiles();
        if (list != null) {
            for (File f : list) {
                decode(f);
            }
        }
    }
    
    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getAbsolutePath());

        if (file.isDirectory()) {
            return;
        }

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        JSONArray array = object.optJSONArray("summaries");
        for (Object o : array) {
            if (o instanceof JSONObject) {
                decode(file.getName(), (JSONObject)o);
            }
        }
    }

    private void decode(String name, JSONObject object) {
        Summary s = SummaryCodec.decode(object);
        JSONObject newObject = SummaryCodec.encode(s);

//        if (! object.similar(newObject)) {
//            String s1 = object.toString();
//            String s2 = newObject.toString();
//
//            if (! s1.equals(s2)) {
//                System.out.println("    check failed: " + name);
//                System.out.println("    old => " + s1);
//                System.out.println("    new => " + s2);
//                fail();
//            }
//        }
    }
}