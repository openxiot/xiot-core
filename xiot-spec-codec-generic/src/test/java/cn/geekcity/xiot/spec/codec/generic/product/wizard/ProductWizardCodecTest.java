package cn.geekcity.xiot.spec.codec.generic.product.wizard;

import cn.geekcity.xiot.spec.codec.generic.TestBase;
import cn.geekcity.xiot.spec.product.wizard.ProductWizard;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.json.JSONObject;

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
        JSONObject object = getJSONObject(file);
        decode(object);
    }

    private void decode(JSONObject object) {
        ProductWizard p = ProductWizardCodec.decode(object);
        JSONObject newObject = ProductWizardCodec.encode(p);
        assertEquals(object, newObject);
    }
}