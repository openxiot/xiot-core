package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.impl.h2;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.JdbcConfigurationH2Impl;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.h2.JdbcConfigurationH2EmbeddedImpl;
import io.vertx.core.json.JsonObject;

public class JdbcConfigurationH2EmbeddedImplCodec {

    public static JsonObject encode(JdbcConfigurationH2Impl c) {
        return c.value();
    }

    // segments:
    //  [0] = ./build/test-ownership
    //  [1] = MODE=MySQL"
    public static JdbcConfigurationH2Impl decode(String[] segments, JsonObject o) {
        String path = segments[0];
        String mode = null;

        if (segments.length > 1) {
            mode = segments[1];
        }

        return new JdbcConfigurationH2EmbeddedImpl(o, mode, path);
    }
}
