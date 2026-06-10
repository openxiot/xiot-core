package cn.geekcity.xiot.spec.codec.generic.product.firmware;

import cn.geekcity.xiot.spec.codec.generic.TestBase;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmwareInstance;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductFirmwareInstanceCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir="/product/firmware/instance";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JSONObject object = getJSONObject(file);
        ProductFirmwareInstance s = ProductFirmwareInstanceCodec.decode(object);
        JSONObject newObject = ProductFirmwareInstanceCodec.encode(s);

        assertEquals(object, newObject);
    }
}