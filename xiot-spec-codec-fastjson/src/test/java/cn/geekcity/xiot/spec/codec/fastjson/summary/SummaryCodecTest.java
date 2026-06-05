package cn.geekcity.xiot.spec.codec.fastjson.summary;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.summary.Summary;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

public class SummaryCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/summary");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        System.out.println("folder: " + resource);

        File file = FileUtil.getFile(resource);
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

        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));
        JSONArray array = object.getJSONArray("summaries");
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