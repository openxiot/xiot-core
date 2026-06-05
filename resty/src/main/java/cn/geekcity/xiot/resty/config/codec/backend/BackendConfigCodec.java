package cn.geekcity.xiot.resty.config.codec.backend;

import cn.geekcity.xiot.resty.config.codec.backend.consumer.ConsumerConfigCodec;
import cn.geekcity.xiot.resty.config.codec.backend.dispatcher.DispatcherConfigCodec;
import cn.geekcity.xiot.resty.config.codec.backend.server.ServerConfigCodec;
import cn.geekcity.xiot.resty.config.typedef.backend.BackendConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.consumer.ConsumerConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.dispatcher.DispatcherConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.server.ServerConfig;
import cn.geekcity.xiot.spec.codec.vertx.jwt.JwtCodec;
import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.codec.JdbcConfigurationCodec;
import cn.geekcity.xiot.support.vertx.database.configuration.jdbc.typedef.JdbcConfiguration;
import io.vertx.core.json.JsonObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BackendConfigCodec {

    public static BackendConfig decode(JsonObject o) {
        List<String> proxy = null;
        JdbcConfiguration database = null;
        ConsumerConfig consumer = null;
        Map<String, DispatcherConfig> dispatcher = null;
        ServerConfig server = null;
        Jwt jwt = null;

        JsonObject proxyObject = o.getJsonObject("proxy", null);
        JsonObject databaseObject = o.getJsonObject("database", null);
        JsonObject consumerObject = o.getJsonObject("consumer", null);
        JsonObject dispatcherObject = o.getJsonObject("dispatcher", null);
        JsonObject serverObject = o.getJsonObject("server", null);
        JsonObject jwtObject = o.getJsonObject("jwt", null);

        if (proxyObject != null) {
            proxy = proxyObject.stream().map(Map.Entry::getKey).collect(Collectors.toList());
        }

        if (databaseObject != null) {
            database = JdbcConfigurationCodec.decode(databaseObject);
        }

        if (consumerObject != null) {
            consumer = ConsumerConfigCodec.decode(consumerObject);
        }

        if (dispatcherObject != null) {
            dispatcher = new HashMap<>();

            for (Map.Entry<String, Object> e : dispatcherObject) {
                String key = e.getKey();
                Object value = e.getValue();

                if (value instanceof JsonObject) {
                    dispatcher.put(key, DispatcherConfigCodec.decode((JsonObject) value));
                }
            }
        }

        if (serverObject != null) {
            server = ServerConfigCodec.decode(serverObject);
        }

        if (jwtObject != null) {
            jwt = JwtCodec.decode(jwtObject);
        }

        return new BackendConfig(proxy, database, consumer, dispatcher, server, jwt);
    }

    public static JsonObject encode(BackendConfig x) {
        JsonObject o = new JsonObject();

        if (x.proxy() != null) {
            JsonObject proxy = new JsonObject();

            for (String s : x.proxy()) {
                proxy.put(s, null);
            }

            o.put("proxy", proxy);
        }

        if (x.database() != null) {
            o.put("database", JdbcConfigurationCodec.encode(x.database()));
        }

        if (x.consumer() != null) {
            o.put("consumer", ConsumerConfigCodec.encode(x.consumer()));
        }

        if (x.dispatcher() != null) {
            JsonObject dispatcher = new JsonObject();

            x.dispatcher().forEach((key, value) -> {
                dispatcher.put(key, DispatcherConfigCodec.encode(value));
            });

            o.put("dispatcher", dispatcher);
        }

        if (x.server() != null) {
            o.put("server", ServerConfigCodec.encode(x.server()));
        }

        if (x.jwt() != null) {
            o.put("jwt", JwtCodec.encode(x.jwt()));
        }

        return o;
    }

    public static JsonObject encode(Map<String, BackendConfig> backends) {
        JsonObject o = new JsonObject();
        backends.forEach((k, v) -> o.put(k, encode(v)));
        return o;
    }

    public static Map<String, BackendConfig> decodeMap(JsonObject backend) {
        Map<String, BackendConfig> map = new HashMap<>();

        for (Map.Entry<String, Object> e : backend) {
            Object v = e.getValue();
            if (v instanceof JsonObject) {
                map.put(e.getKey(), decode((JsonObject) v));
            }
        }

        return map;
    }
}
