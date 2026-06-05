package cn.geekcity.xiot.support.vertx.database.helper;

import io.vertx.core.json.JsonObject;

public class JdbcTypeHelper {

    public static String getType(JsonObject o) {
        String url = o.getString("url", null);
        if (url != null) {
            return getType(url);
        }

        String jdbcUrl = o.getString("jdbcUrl", null);
        if (jdbcUrl != null) {
            return getType(jdbcUrl);
        }

        throw new IllegalArgumentException("invalid configuration, url or jdbcUrl not found!");

    }

    public static String getType(String url) {
        if (url.startsWith("jdbc:h2")) {
            return "h2";
        } else if (url.startsWith("jdbc:mysql")) {
            return "mysql";
        }

        throw new IllegalArgumentException("invalid url: " + url);
    }
}
