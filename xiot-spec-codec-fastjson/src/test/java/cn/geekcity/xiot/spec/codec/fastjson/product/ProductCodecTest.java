package cn.geekcity.xiot.spec.codec.fastjson.product;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FileUtil;
import cn.geekcity.xiot.spec.product.Product;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class ProductCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/product");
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
        JSONArray array = object.getJSONArray("products");
        for (Object o : array) {
            if (o instanceof JSONObject) {
                decode((JSONObject)o);
            }
        }
    }

    private void decode(JSONObject object) {
        Product p = ProductCodec.decode(object);
        JSONObject newObject = ProductCodec.encode(p);
        assertEquals(object.toString(), newObject.toString());
    }
}