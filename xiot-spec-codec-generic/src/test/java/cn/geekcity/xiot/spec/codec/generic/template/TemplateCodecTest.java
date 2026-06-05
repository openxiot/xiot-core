package cn.geekcity.xiot.spec.codec.generic.template;

import cn.geekcity.xiot.spec.template.DeviceTemplate;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.Objects;

import static org.junit.Assert.fail;

/**
 * Author zhanghaitao039
 * create 2021/10/26 11:14 上午
 */
public class TemplateCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/templates");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File file = new File(homePath);
        if (file.isFile()) {
            decode(file);
            return;
//            throw new IllegalArgumentException("invalid folder: " + resource);
        }

        for (File f : Objects.requireNonNull(file.listFiles())) {
            decode(f);
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getName());

        if (file.isDirectory()) {
            throw new IllegalArgumentException("invalid file: " + file.getName());
        }

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        DeviceTemplate device = DeviceTemplateCodec.decode(object);
        JSONObject newObject = DeviceTemplateCodec.encode(device);
        if (!object.similar(newObject)) {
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
