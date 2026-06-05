package cn.geekcity.xiot.spec.codec.fastjson.lifecycle.c2c;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class CloudConfigWithLifecycleCodecTest {
    @Test
    public void test() throws IOException {
        decodeRequest("/lifecycle/c2c");
    }

    private void decodeRequest(String resource) throws IOException {
        File folder = FileUtil.getFile(resource);

        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decode(file);
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getAbsolutePath());

        if (file.isDirectory()) {
            return;
        }

        JSONObject object = JSON.parseObject(new String(Files.readAllBytes(file.toPath())));
        JSONObject newObject = CloudConfigWithLifecycleCodec.encode(CloudConfigWithLifecycleCodec.decode(object));

        if (!object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();

            if (!s1.equals(s2)) {
                System.out.println("    check failed: " + file.getName());
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }
}
