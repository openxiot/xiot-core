package cn.geekcity.xiot.spec.codec.fastjson.error;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.error.IotError;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

/**
 * IoTErrorTest @author dst on 2020/10/21 15:02
 */
public class IotErrorTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/error");
    }

    private void decodeRequest(String resource) throws URISyntaxException, IOException {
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
        JSONArray array = object.getJSONArray("errors");
        for (Object o : array) {
            if (o instanceof JSONObject) {
                decode(file.getName(), (JSONObject)o);
            }
        }
    }

    private void decode(String name, JSONObject object) {
        IotError s = IotErrorCodec.decode(object);
        JSONObject newObject = IotErrorCodec.encode(s);

        if (! object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();

            if (! s1.equals(s2)) {
                System.out.println("    check failed: " + name);
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
                fail();
            }
        }
    }
}
