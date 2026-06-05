package cn.geekcity.xiot.resty.config.codec.backend.consumer.impl;

import cn.geekcity.xiot.resty.config.typedef.backend.consumer.ConsumerConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.consumer.impl.ConsumerConfigEventbusImpl;
import io.vertx.core.json.JsonObject;

public class ConsumerConfigEventbusImplCodec {

    public static ConsumerConfigEventbusImpl decode(JsonObject o) {
        JsonObject http = o.getJsonObject(ConsumerConfig.Type.EVENTBUS.toString(), null);
        String address = http.getString("address", null);
        return new ConsumerConfigEventbusImpl(address);
    }

    public static JsonObject encode(ConsumerConfigEventbusImpl x) {
        return new JsonObject()
                .put("type", x.type().toString())
                .put(x.type().toString(),
                        new JsonObject()
                                .put("address", x.address())
                );
    }
}
