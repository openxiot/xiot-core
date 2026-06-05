package cn.geekcity.xiot.resty.config.codec;

import cn.geekcity.xiot.resty.config.typedef.Config;
import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ConfigCodecTest {

    @Test
    public void test() {
        JsonObject object = FileInResources.getInstance().getJsonObjectBlocking("/config.json");
        Config config = ConfigCodec.decode(object);
        JsonObject newObject = ConfigCodec.encode(config);
        assertEquals(object, newObject);
    }
}
