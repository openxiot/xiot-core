package cn.geekcity.xiot.spec.codec.fastjson.app;

import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.app.Application;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class ApplicationCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/app");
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

        JSONObject object = JSONObject.parseObject(new String(Files.readAllBytes(file.toPath())));
        Application app = ApplicationCodec.decode(object);
        JSONObject newObject = ApplicationCodec.encode(app);
        assertEquals(object, newObject);
    }
}