package cn.geekcity.xiot.resty.config.codec;

import cn.geekcity.xiot.resty.config.codec.web.WebConfigCodec;
import cn.geekcity.xiot.resty.config.codec.proxy.ProxyConfigCodec;
import cn.geekcity.xiot.resty.config.codec.backend.BackendConfigCodec;
import cn.geekcity.xiot.resty.config.typedef.Config;
import io.vertx.core.json.JsonObject;

public class ConfigCodec {

    public static Config decode(JsonObject o) {
        JsonObject s = o.getJsonObject("services");
        return new Config(
                ProxyConfigCodec.decodeMap(s.getJsonObject("proxy")),
                BackendConfigCodec.decodeMap(s.getJsonObject("backend")),
                WebConfigCodec.decodeMap(s.getJsonObject("web"))
        );
    }

    public static JsonObject encode(Config x) {
        JsonObject o = new JsonObject();

        o.put("proxy", ProxyConfigCodec.encode(x.proxies()));
        o.put("backend", BackendConfigCodec.encode(x.backends()));
        o.put("web", WebConfigCodec.encode(x.webs()));

        return new JsonObject().put("services", o);
    }
}
