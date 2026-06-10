package cn.geekcity.xiot.spec.codec.vertx.product.firmware;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmwareInstance;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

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
        JsonObject object = getJSONObject(file);
        ProductFirmwareInstance s = ProductFirmwareInstanceCodec.decode(object);
        JsonObject newObject = ProductFirmwareInstanceCodec.encode(s);

        assertJSONObject(object, newObject);
    }
}