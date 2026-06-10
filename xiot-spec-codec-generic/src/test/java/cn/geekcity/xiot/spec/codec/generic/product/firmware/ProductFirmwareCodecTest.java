package cn.geekcity.xiot.spec.codec.generic.product.firmware;

import cn.geekcity.xiot.spec.codec.generic.TestBase;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmware;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

@RunWith(Parameterized.class)
public class ProductFirmwareCodecTest extends TestBase {

    @Parameterized.Parameters(name = "{0}")
    public static Collection<File> data() {
        String dir="/product/firmware";
        return getFiles(dir);
    }

    @Test
    public void decode() throws IOException {
        JSONObject object = getJSONObject(file);
        ProductFirmware s = ProductFirmwareCodec.decode(object);
        JSONObject newObject = ProductFirmwareCodec.encode(s);

        assertEquals(object, newObject);
    }
}