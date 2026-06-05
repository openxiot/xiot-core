package cn.geekcity.xiot.spec.codec.fastjson.rule;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.rule.Rule;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class RuleCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        System.out.println("--- AutomationCodecTest ---");
        test("/rule");
    }

    private void test(String resource) throws URISyntaxException, IOException {
        System.out.println("test: " + resource);

        File file = FileUtil.getFile(resource);
        if (file.isFile()) {
            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        File[] list = file.listFiles();
        if (list != null) {
            for (File f : list) {
                test(f);
            }
        }
    }

    private void test(File file) throws IOException {
        System.out.println("test: " + file.getName());

        if (file.isDirectory()) {
            return;
        }


        testFile(file);
    }

    private void testFile(File file) throws IOException {
        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));
        Rule a = RuleCodec.decode(object);
        JSONObject newObject = RuleCodec.encode(a);
        if (!object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();
            System.out.println("    old => " + s1);
            System.out.println("    new => " + s2);
            fail();
        }
    }
}