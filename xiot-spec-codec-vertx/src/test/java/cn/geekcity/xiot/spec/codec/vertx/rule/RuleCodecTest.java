package cn.geekcity.xiot.spec.codec.vertx.rule;

import cn.geekcity.xiot.spec.rule.Rule;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class RuleCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/rule");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        System.out.println("test: " + resource);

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
        System.out.println("test: " + file.getName());

        if (file.isDirectory()) {
            return;
        }
        test(file);
    }

    private void test(File file) throws IOException {

        JsonObject jsonObject = new JsonObject(new String(Files.readAllBytes(file.toPath())));
        Rule rule = RuleCodec.decode(jsonObject);
        JsonObject newObject = RuleCodec.encode(rule);
        assertEquals(jsonObject, newObject);
    }
}