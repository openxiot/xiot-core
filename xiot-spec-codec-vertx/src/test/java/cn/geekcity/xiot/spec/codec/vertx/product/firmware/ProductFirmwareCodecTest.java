package cn.geekcity.xiot.spec.codec.vertx.product.firmware;

import cn.geekcity.xiot.spec.codec.vertx.TestBase;
import cn.geekcity.xiot.spec.product.firmware.ProductFirmware;
import io.vertx.core.json.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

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
        JsonObject object = getJSONObject(file);
        ProductFirmware s = ProductFirmwareCodec.decode(object);
        JsonObject newObject = ProductFirmwareCodec.encode(s);

        assertJSONObject(object, newObject);
    }
}