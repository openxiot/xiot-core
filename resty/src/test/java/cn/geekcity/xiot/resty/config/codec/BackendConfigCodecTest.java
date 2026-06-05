package cn.geekcity.xiot.resty.config.codec;

import cn.geekcity.xiot.resty.config.codec.backend.BackendConfigCodec;
import cn.geekcity.xiot.resty.config.typedef.backend.BackendConfig;
import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BackendConfigCodecTest {

    @Test
    public void test() {
        JsonObject object = FileInResources.getInstance().getJsonObjectBlocking("/backend/backend.1.json");
        BackendConfig config = BackendConfigCodec.decode(object);
        JsonObject newObject = BackendConfigCodec.encode(config);
        assertEquals(object, newObject);
    }
}
