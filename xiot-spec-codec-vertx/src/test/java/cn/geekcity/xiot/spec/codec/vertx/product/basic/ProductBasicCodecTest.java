package cn.geekcity.xiot.spec.codec.vertx.product.basic;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.basic.ProductBasic;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductBasicCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir = "/product/basic";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JsonObject object = getJSONObject(file);
        JsonArray array = object.getJsonArray("products", new JsonArray());
        for (Object o : array) {
            if (o instanceof JsonObject) {
                decode((JsonObject)o);
            }
        }
    }

    private void decode(JsonObject object) {
        ProductBasic p = ProductBasicCodec.decode(object);
        JsonObject newObject = ProductBasicCodec.encode(p);
        assertJSONObject(object, newObject);
    }
}