package cn.geekcity.xiot.spec.codec.fastjson.template;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.template.DeviceTemplate;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.fail;

/**
 * Author zhanghaitao039
 * create 2021/10/26 11:14 上午
 */
public class TemplateCodecTest {

    private final List<String> skipFiles = new ArrayList<>();

    @Before
    public void initSkip() {
        skipFiles.add("urn_knowin-spec_device_gateway_00000001_ks_insight_1.json");
//        skipFiles.add("urn_miot-spec-v2_device_light_0000A001_ks_light_1.json");
    }

    @Test
    public void test() throws URISyntaxException, IOException {
        decode("/templates/urn_miot-spec-v2_device_light_0000A001_ks_light_1.json");
    }

    private void decode(String resource) throws URISyntaxException, IOException {
        System.out.println("folder: " + resource);

        File file = FileUtil.getFile(resource);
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
        if (skip(file.getName())) {
            return;
        }
        System.out.println("check: " + file.getName());

        if (file.isDirectory()) {
            throw new IllegalArgumentException("invalid file: " + file.getName());
        }

        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));
        DeviceTemplate device = DeviceTemplateCodec.decode(object);
        JSONObject newObject = DeviceTemplateCodec.encode(device);
        if (!object.equals(newObject)) {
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

    private boolean skip(String filename) {
        return skipFiles.contains(filename);
    }
}
