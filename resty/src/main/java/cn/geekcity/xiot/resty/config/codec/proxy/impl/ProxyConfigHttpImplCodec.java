package cn.geekcity.xiot.resty.config.codec.proxy.impl;

import cn.geekcity.xiot.resty.config.typedef.proxy.ProxyConfig;
import cn.geekcity.xiot.resty.config.typedef.proxy.impl.ProxyConfigHttpImpl;
import io.vertx.core.json.JsonObject;

public class ProxyConfigHttpImplCodec {

    public static ProxyConfigHttpImpl decode(JsonObject o) {
        JsonObject http = o.getJsonObject(ProxyConfig.Type.HTTP.toString(), null);
        String host = http.getString("host", null);
        int port = http.getInteger("port", 0);
        return new ProxyConfigHttpImpl(host, port);
    }

    public static JsonObject encode(ProxyConfigHttpImpl x) {
        return new JsonObject()
                .put("type", x.type().toString())
                .put(x.type().toString(),
                        new JsonObject()
                                .put("host", x.host())
                                .put("port", x.port())
                );
    }
}
