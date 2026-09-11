package cn.geekcity.xiot.spec.codec.vertx.product.controller;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.controller.ProductController;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductControllerCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir = "/product/controller";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JsonObject object = getJSONObject(file);
        decode(object);
    }

    private void decode(JsonObject object) {
        ProductController p = ProductControllerCodec.decode(object);
        JsonObject newObject = ProductControllerCodec.encode(p);
        assertJSONObject(object, newObject);
    }
}