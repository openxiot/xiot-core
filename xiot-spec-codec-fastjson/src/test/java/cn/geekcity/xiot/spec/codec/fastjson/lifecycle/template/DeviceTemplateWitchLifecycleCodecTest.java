package cn.geekcity.xiot.spec.codec.fastjson.lifecycle.template;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

public class DeviceTemplateWitchLifecycleCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/lifecycle/template");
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
        JSONObject newObject = DeviceTemplateWithLifecycleCodec.encode(DeviceTemplateWithLifecycleCodec.decode(object));

        // BUG!
//        if (! object.similar(newObject)) {
//            String s1 = object.toString();
//            String s2 = newObject.toString();
//
//            if (! s1.equals(s2)) {
//                System.out.println("    check failed: " + file.getName());
//                System.out.println("    old => " + s1);
//                System.out.println("    new => " + s2);
//                fail();
//            }
//        }
    }
}
