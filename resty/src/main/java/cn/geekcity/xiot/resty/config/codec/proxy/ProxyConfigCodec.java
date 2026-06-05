package cn.geekcity.xiot.resty.config.codec.proxy;

import cn.geekcity.xiot.resty.config.codec.proxy.impl.ProxyConfigEventbusImplCodec;
import cn.geekcity.xiot.resty.config.codec.proxy.impl.ProxyConfigHttpImplCodec;
import cn.geekcity.xiot.resty.config.typedef.proxy.ProxyConfig;
import cn.geekcity.xiot.resty.config.typedef.proxy.impl.ProxyConfigEventbusImpl;
import cn.geekcity.xiot.resty.config.typedef.proxy.impl.ProxyConfigHttpImpl;
import io.vertx.core.json.JsonObject;

import java.util.HashMap;
import java.util.Map;

public class ProxyConfigCodec {

    public static ProxyConfig decode(JsonObject o) {
        String type = o.getString("type");
        switch (type) {
            case "eventbus":
                return ProxyConfigEventbusImplCodec.decode(o);

            case "http":
                return ProxyConfigHttpImplCodec.decode(o);

            default:
                return null;
        }
    }

    public static JsonObject encode(ProxyConfig x) {
        if (x instanceof ProxyConfigEventbusImpl) {
            return ProxyConfigEventbusImplCodec.encode((ProxyConfigEventbusImpl) x);
        } else if (x instanceof ProxyConfigHttpImpl) {
            return ProxyConfigHttpImplCodec.encode((ProxyConfigHttpImpl) x);
        }

        return new JsonObject();
    }

    public static JsonObject encode(Map<String, ProxyConfig> proxies) {
        JsonObject o = new JsonObject();
        proxies.forEach((k, v) -> o.put(k, encode(v)));
        return o;
    }

    public static Map<String, ProxyConfig> decodeMap(JsonObject proxy) {
        Map<String, ProxyConfig> map = new HashMap<>();

        for (Map.Entry<String, Object> e : proxy) {
            Object v = e.getValue();
            if (v instanceof JsonObject) {
                map.put(e.getKey(), decode((JsonObject) v));
            }
        }

        return map;
    }
}
