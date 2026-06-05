package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.impl.JdbcConfigurationH2ImplCodec;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.impl.JdbcConfigurationMysqlImplCodec;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.JdbcConfiguration;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.JdbcConfigurationH2Impl;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.JdbcConfigurationMySqlImpl;
import io.vertx.core.json.JsonObject;

public class JdbcConfigurationCodec {


    public static JsonObject encode(JdbcConfiguration c) {
        if (c instanceof JdbcConfigurationMySqlImpl) {
            return JdbcConfigurationMysqlImplCodec.encode((JdbcConfigurationMySqlImpl) c);
        }

        if (c instanceof JdbcConfigurationH2Impl) {
            return JdbcConfigurationH2ImplCodec.encode((JdbcConfigurationH2Impl) c);
        }

        return new JsonObject();
    }

    public static JdbcConfiguration decode(JsonObject o) {
        String url = o.getString("url", null);
        if (url != null) {
            return decode(url, o);
        }

        String jdbcUrl = o.getString("jdbcUrl", null);
        if (jdbcUrl != null) {
            return decode(jdbcUrl, o);
        }

        throw new IllegalArgumentException("invalid configuration, url or jdbcUrl not found!");
    }

    public static JdbcConfiguration decode(String url, JsonObject o) {
        if (url.startsWith("jdbc:h2")) {
            return JdbcConfigurationH2ImplCodec.decode(url, o);
        } else if (url.startsWith("jdbc:mysql")) {
            return JdbcConfigurationMysqlImplCodec.decode(url, o);
        }

        throw new IllegalArgumentException("invalid JdbcConfiguration: " + o);
    }
}
