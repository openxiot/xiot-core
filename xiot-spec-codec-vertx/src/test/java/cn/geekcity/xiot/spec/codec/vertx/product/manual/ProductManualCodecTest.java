package cn.geekcity.xiot.spec.codec.vertx.product.manual;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.manual.ProductManual;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductManualCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir = "/product/manual";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JsonObject object = getJSONObject(file);
        decode(object);
    }

    private void decode(JsonObject object) {
        ProductManual p = ProductManualCodec.decode(object);
        JsonObject newObject = ProductManualCodec.encode(p);
        assertJSONObject(object, newObject);
    }
}