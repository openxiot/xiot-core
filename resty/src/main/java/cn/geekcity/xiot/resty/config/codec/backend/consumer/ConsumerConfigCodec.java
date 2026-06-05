package cn.geekcity.xiot.resty.config.codec.backend.consumer;

import cn.geekcity.xiot.resty.config.codec.backend.consumer.impl.ConsumerConfigEventbusImplCodec;
import cn.geekcity.xiot.resty.config.typedef.backend.consumer.ConsumerConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.consumer.impl.ConsumerConfigEventbusImpl;
import io.vertx.core.json.JsonObject;

public class ConsumerConfigCodec {

    public static ConsumerConfig decode(JsonObject o) {
        String type = o.getString("type");
        switch (type) {
            case "eventbus":
                return ConsumerConfigEventbusImplCodec.decode(o);

            default:
                return null;
        }
    }

    public static JsonObject encode(ConsumerConfig x) {
        if (x instanceof ConsumerConfigEventbusImpl) {
            return ConsumerConfigEventbusImplCodec.encode((ConsumerConfigEventbusImpl) x);
        }

        return new JsonObject();
    }
}
