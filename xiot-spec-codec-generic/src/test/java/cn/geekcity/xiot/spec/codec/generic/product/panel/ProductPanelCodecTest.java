package cn.geekcity.xiot.spec.codec.generic.product.panel;

import cn.geekcity.xiot.spec.codec.generic.TestBase;
import cn.geekcity.xiot.spec.product.controller.ProductPanel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.json.JSONObject;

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
        JSONObject object = getJSONObject(file);
        decode(object);
    }

    private void decode(JSONObject object) {
        ProductPanel p = ProductPanelCodec.decode(object);
        JSONObject newObject = ProductPanelCodec.encode(p);
        assertEquals(object, newObject);
    }
}