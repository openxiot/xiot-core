package cn.geekcity.xiot.spec.codec.vertx.product.wizard;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.wizard.ProductWizard;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductWizardCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir = "/product/wizard";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JsonObject object = getJSONObject(file);
        decode(object);
    }

    private void decode(JsonObject object) {
        ProductWizard p = ProductWizardCodec.decode(object);
        JsonObject newObject = ProductWizardCodec.encode(p);
        assertJSONObject(object, newObject);
    }
}