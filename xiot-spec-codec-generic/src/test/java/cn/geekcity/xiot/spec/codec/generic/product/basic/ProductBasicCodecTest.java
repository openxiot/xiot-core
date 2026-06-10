package cn.geekcity.xiot.spec.codec.generic.product.basic;

import cn.geekcity.xiot.spec.codec.generic.TestBase;
import cn.geekcity.xiot.spec.product.basic.ProductBasic;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductBasicCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() throws IOException {
        String dir = "/product/basic";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        JSONArray array = object.getJSONArray("products");
        for (Object o : array) {
            if (o instanceof JSONObject) {
                decode((JSONObject)o);
            }
        }
    }

    private void decode(JSONObject object) {
        ProductBasic p = ProductBasicCodec.decode(object);
        JSONObject newObject = ProductBasicCodec.encode(p);
        assertEquals(object, newObject);
    }
}