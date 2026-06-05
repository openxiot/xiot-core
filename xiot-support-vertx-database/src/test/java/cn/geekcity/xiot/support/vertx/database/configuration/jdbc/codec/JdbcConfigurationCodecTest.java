package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.JdbcConfiguration;
import cn.geekcity.xiot.utils.resources.FileInResources;
import io.vertx.core.json.JsonObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class JdbcConfigurationCodecTest {

    @Test
    public void test() {
        test("/configuration/jdbc/c3p0-h2.json");
        test("/configuration/jdbc/c3p0-mysql.json");
        test("/configuration/jdbc/hikaricp-h2.embedded.json");
        test("/configuration/jdbc/hikaricp-h2.remote.1.json");
        test("/configuration/jdbc/hikaricp-h2.remote.2.json");
        test("/configuration/jdbc/hikaricp-mysql.json");
    }

    private void test(String file) {
        JsonObject object = FileInResources.getInstance().getJsonObjectBlocking(file);
        JdbcConfiguration config = JdbcConfigurationCodec.decode(object);
        JsonObject newObject = JdbcConfigurationCodec.encode(config);
        assertEquals(object, newObject);
    }
}
