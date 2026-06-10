package cn.geekcity.xiot.spec.codec.generic.product.manual;

import cn.geekcity.xiot.spec.codec.generic.TestBase;
import cn.geekcity.xiot.spec.product.manual.ProductManual;
import org.json.JSONObject;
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
        JSONObject object = getJSONObject(file);
        decode(object);
    }

    private void decode(JSONObject object) {
        ProductManual p = ProductManualCodec.decode(object);
        JSONObject newObject = ProductManualCodec.encode(p);
        assertEquals(object, newObject);
    }
}