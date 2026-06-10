package cn.geekcity.xiot.spec.codec.vertx.product;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.Product;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir = "/product";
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
        Product p = ProductCodec.decode(object);
        JsonObject newObject = ProductCodec.encode(p);
        assertJSONObject(object, newObject);
    }
}