package cn.geekcity.xiot.spec.codec.vertx.product.instance;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.instance.ProductInstance;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductInstanceCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir = "/product/instance";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JsonObject object = getJSONObject(file);
        decode(object);
    }

    private void decode(JsonObject object) {
        ProductInstance p = ProductInstanceCodec.decode(object);
        JsonObject newObject = ProductInstanceCodec.encode(p);
        assertJSONObject(object, newObject);
    }
}