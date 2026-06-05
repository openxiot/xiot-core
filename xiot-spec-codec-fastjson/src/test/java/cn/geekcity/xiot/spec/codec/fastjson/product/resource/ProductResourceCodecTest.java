package cn.geekcity.xiot.spec.codec.fastjson.product.resource;


import cn.geekcity.xiot.spec.product.resource.ProductResource;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;

import static org.junit.Assert.fail;

public class ProductResourceCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/product/resource");
    }

    private void decodeRequest(String resource) throws IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File folder = new File(homePath);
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
        decode(object);
    }

    private void decode(JSONObject object) {
        ProductResource s = ProductResourceCodec.decode(object);
        JSONObject newObject = ProductResourceCodec.encode(s);
        if (!object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();

            if (!s1.equals(s2)) {
                System.out.println("    check failed: ");
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);

                //fastjson默认将数字转成integer，但是实体是long，因此转一下在比较
                newObject.getJSONArray("versions").forEach(x -> {
                    JSONObject jo = ((JSONObject) x);
                    jo.put("size", Integer.parseInt(jo.get("size") + ""));
                });
                s1 = object.toString();
                s2 = newObject.toString();
                if (!object.equals(newObject) && !s1.equals(s2)) {
                    fail();
                }
            }
        }
    }
}