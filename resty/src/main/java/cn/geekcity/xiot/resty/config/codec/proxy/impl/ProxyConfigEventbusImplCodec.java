package cn.geekcity.xiot.resty.config.codec.proxy.impl;

import cn.geekcity.xiot.resty.config.typedef.proxy.ProxyConfig;
import cn.geekcity.xiot.resty.config.typedef.proxy.impl.ProxyConfigEventbusImpl;
import io.vertx.core.json.JsonObject;

public class ProxyConfigEventbusImplCodec {

    public static ProxyConfigEventbusImpl decode(JsonObject o) {
        JsonObject http = o.getJsonObject(ProxyConfig.Type.EVENTBUS.toString(), null);
        String address = http.getString("address", null);
        return new ProxyConfigEventbusImpl(address);
    }

    public static JsonObject encode(ProxyConfigEventbusImpl x) {
        return new JsonObject()
                .put("type", x.type().toString())
                .put(x.type().toString(),
                        new JsonObject()
                                .put("address", x.address())
                );
    }
}
