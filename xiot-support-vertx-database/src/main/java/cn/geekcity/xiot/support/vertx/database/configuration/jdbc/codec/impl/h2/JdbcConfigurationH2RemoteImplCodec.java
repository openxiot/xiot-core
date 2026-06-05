package cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.impl.h2;

import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.JdbcConfigurationH2Impl;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.impl.h2.JdbcConfigurationH2RemoteImpl;
import io.vertx.core.json.JsonObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JdbcConfigurationH2RemoteImplCodec {

    private static final String REGEX = "tcp://([^/]+)/";

    public static JsonObject encode(JdbcConfigurationH2Impl c) {
        return c.value();
    }

    // segments:
    //  [0] = tcp://192.168.0.12/c:/h2/test
    //  [1] = MODE=MySQL"
    // 取HOST部分的正则表达式
    //   \/\/([^/]+)\/
    public static JdbcConfigurationH2RemoteImpl decode(String[] segments, JsonObject o) {
        String host = null;
        int port = 0;
        String database = null;
        String mode = null;

        System.out.println("=== segments[0]: " + segments[0]);

        // TODO: 这里待优化，应该用一个正则表达式，取出所有字段
        Pattern pattern = Pattern.compile(REGEX);
        Matcher matcher = pattern.matcher(segments[0]);

        if (matcher.find()) {
            // tcp://192.168.0.12/
            // tcp://192.168.0.12:8082/
            String match = matcher.group();
            database = segments[0].replace(match, "");

            String hostAndPort = match.replace("tcp://", "").replace("/", "");
            String[] a = hostAndPort.split(":");
            host = a[0];
            if (a.length == 2) {
                port = Integer.parseInt(a[1]);
            }
        } else {
            throw new IllegalArgumentException("invalid JdbcConfiguration: " + o);
        }

        if (segments.length > 1) {
            mode = segments[1];
        }

//        System.out.println("host: " + host);
//        System.out.println("port: " + port);
//        System.out.println("database: " + database);

        return new JdbcConfigurationH2RemoteImpl(o, mode, host, port, database);
    }
}
