package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.impl;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.impl.h2.JdbcConfigurationH2EmbeddedImplCodec;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.impl.h2.JdbcConfigurationH2RemoteImplCodec;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.JdbcConfigurationH2Impl;
import io.vertx.core.json.JsonObject;

public class JdbcConfigurationH2ImplCodec {

    public static JsonObject encode(JdbcConfigurationH2Impl c) {
        return c.value();
    }

    // "jdbc:h2:./build/test-ownership;MODE=MySQL",
    // "jdbc:h2:tcp://192.168.0.12/c:/h2/test;MODE=MySQL",
    public static JdbcConfigurationH2Impl decode(String url, JsonObject o) {
        String[] segments = url.replace("jdbc:h2:", "").split(";");
        if (segments[0].startsWith("tcp")) {
            return JdbcConfigurationH2RemoteImplCodec.decode(segments, o);
        }

        return JdbcConfigurationH2EmbeddedImplCodec.decode(segments, o);
    }
}
