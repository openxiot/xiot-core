package cn.geekcity.xiot.spec.codec.generic.rule;

import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.Objects;

import static org.junit.Assert.fail;

public class RuleCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        System.out.println("--- RuleCodecTest ---");
        test("/rule");
    }

    private void test(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File file = new File(homePath);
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
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        JSONObject newObject = RuleCodec.encode(Objects.requireNonNull(RuleCodec.decode(object)));

        if (! object.similar(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();

            System.out.println("    check failed: " );
            System.out.println("    old => " + s1);
            System.out.println("    new => " + s2);
            fail();
        }
    }
}