package cn.geekcity.xiot.resty.config.codec.web.http;

import cn.geekcity.xiot.resty.config.typedef.web.http.HttpConfig;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HttpConfigCodec {

    public static HttpConfig decode(JsonObject o) {
        List<String> list = null;

        String host = o.getString("host", null);
        int port = o.getInteger("port", 8080);
        JsonObject proxy = o.getJsonObject("proxy", null);

        if (proxy != null) {
            list = new ArrayList<>();
            for (Map.Entry<String, Object> e : proxy) {
                list.add(e.getKey());
            }
        }

        return new HttpConfig(host, port, list);
    }

    public static JsonObject encode(HttpConfig x) {
        JsonObject o = new JsonObject();

        if (x.host() != null) {
            o.put("host", x.host());
        }

        o.put("port", x.port());

        if (x.proxy() != null) {
            JsonObject proxy = new JsonObject();
            for (String s : x.proxy()) {
                proxy.put(s, null);
            }

            o.put("proxy", proxy);
        }

        return o;
    }
}
