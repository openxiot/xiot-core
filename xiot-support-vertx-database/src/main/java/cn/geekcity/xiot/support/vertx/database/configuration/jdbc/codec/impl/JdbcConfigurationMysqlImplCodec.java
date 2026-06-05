package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.impl;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.JdbcConfigurationMySqlImpl;
import io.vertx.core.json.JsonObject;

public class JdbcConfigurationMysqlImplCodec {

    public static JsonObject encode(JdbcConfigurationMySqlImpl c) {
        return c.value();
//        String url = String.format("jdbc:%s://%s:%d", c.type(), c.host(), c.port());
//
//        JsonObject o = new JsonObject();
//        o.put("url", url);
//        o.put("datasourceName", c.datasourceName());
//        o.put("database", c.database());
//        o.put("username", c.username());
//        o.put("password", c.password());
//        o.put("max_pool_size", c.maxPoolSize());
//        o.put("acquire_retry_attempts", c.acquireRetryAttempts());
//
//        if (c.providerClass() != null) {
//            o.put("provider_class", c.providerClass());
//        }
//
//        return o;
    }

//    public static JdbcConfigurationMySqlImpl decode(String url, JsonObject o) {
//        String[] segments = url.replace("jdbc:mysql://", "").split(":");
//
//        if (segments.length >= 2) {
//            String host = segments[0].replace("//", "");
//            int port = Integer.parseInt(segments[1]);
//            return new JdbcConfigurationMySqlImpl(host, port, o);
//        }
//
//        throw new IllegalArgumentException("invalid JdbcConfigurationMysql: " + o);
//    }


    // jdbc:mysql://rm-8vb3q2dpj23xwmo67oo.mysql.zhangbei.rds.aliyuncs.com:3306/tiger
    public static JdbcConfigurationMySqlImpl decode(String url, JsonObject o) {
        String[] segments = url.split("://");

        if (segments.length >= 2) {
            if (segments[0].equals("jdbc:mysql")) {
                String[] a = segments[1].split(":");
                if (a.length >= 2) {
                    String host = a[0];
                    String[] b = a[1].split("/");
                    if (b.length >= 2) {
                        int port = Integer.parseInt(b[0]);
                        String database = b[1];
                        return new JdbcConfigurationMySqlImpl(host, port, database, o);
                    }
                }
            }
        }

        throw new IllegalArgumentException("invalid url: " + url);
    }
}
