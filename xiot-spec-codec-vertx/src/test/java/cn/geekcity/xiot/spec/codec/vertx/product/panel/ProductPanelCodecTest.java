package cn.geekcity.xiot.spec.codec.vertx.product.panel;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.panel.ProductPanel;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductPanelCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir = "/product/panel";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JsonObject object = getJSONObject(file);
        decode(object);
    }

    private void decode(JsonObject object) {
        ProductPanel p = ProductPanelCodec.decode(object);
        JsonObject newObject = ProductPanelCodec.encode(p);
        assertJSONObject(object, newObject);
    }
}