package cn.geekcity.xiot.resty.config.codec.web;

import cn.geekcity.xiot.resty.config.codec.backend.BackendConfigCodec;
import cn.geekcity.xiot.resty.config.typedef.backend.BackendConfig;
import cn.geekcity.xiot.resty.config.typedef.web.WebConfig;
import cn.geekcity.xiot.resty.config.typedef.web.http.HttpConfig;
import cn.geekcity.xiot.resty.config.codec.web.http.HttpConfigCodec;
import io.vertx.core.json.JsonObject;

import java.util.HashMap;
import java.util.Map;

public class WebConfigCodec {

    public static WebConfig decode(JsonObject o) {
        JsonObject httpConfig = o.getJsonObject("http", null);
        JsonObject backendConfig = o.getJsonObject("backend", null);

        HttpConfig a = httpConfig != null ? HttpConfigCodec.decode(httpConfig) : null;
        BackendConfig b = backendConfig != null ? BackendConfigCodec.decode(backendConfig) : null;

        return new WebConfig(a, b);
    }

    public static JsonObject encode(WebConfig x) {
        JsonObject o = new JsonObject();

        if (x.http() != null) {
            o.put("http", HttpConfigCodec.encode(x.http()));
        }

        if (x.backend() != null) {
            o.put("backend", BackendConfigCodec.encode(x.backend()));
        }

        return o;
    }

    public static JsonObject encode(Map<String, WebConfig> https) {
        JsonObject o = new JsonObject();
        https.forEach((k, v) -> o.put(k, encode(v)));
        return o;
    }

    public static Map<String, WebConfig> decodeMap(JsonObject http) {
        Map<String, WebConfig> map = new HashMap<>();

        for (Map.Entry<String, Object> e : http) {
            Object v = e.getValue();
            if (v instanceof JsonObject) {
                map.put(e.getKey(), decode((JsonObject) v));
            }
        }

        return map;
    }
}
