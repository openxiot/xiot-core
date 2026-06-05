package cn.geekcity.xiot.resty.config.codec.backend.dispatcher.impl;

import cn.geekcity.xiot.resty.config.typedef.backend.dispatcher.DispatcherConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.dispatcher.impl.DispatcherConfigEventbusImpl;
import io.vertx.core.json.JsonObject;

public class DispatcherConfigEventbusImplCodec {

    public static DispatcherConfigEventbusImpl decode(JsonObject o) {
        JsonObject http = o.getJsonObject(DispatcherConfig.Type.EVENTBUS.toString(), null);
        String address = http.getString("address", null);
        return new DispatcherConfigEventbusImpl(address);
    }

    public static JsonObject encode(DispatcherConfigEventbusImpl x) {
        return new JsonObject()
                .put("type", x.type().toString())
                .put(x.type().toString(),
                        new JsonObject()
                                .put("address", x.address())
                );
    }
}
