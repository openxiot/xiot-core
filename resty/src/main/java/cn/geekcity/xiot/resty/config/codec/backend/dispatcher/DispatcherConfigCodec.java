package cn.geekcity.xiot.resty.config.codec.backend.dispatcher;

import cn.geekcity.xiot.resty.config.codec.backend.dispatcher.impl.DispatcherConfigEventbusImplCodec;
import cn.geekcity.xiot.resty.config.typedef.backend.dispatcher.DispatcherConfig;
import cn.geekcity.xiot.resty.config.typedef.backend.dispatcher.impl.DispatcherConfigEventbusImpl;
import io.vertx.core.json.JsonObject;

public class DispatcherConfigCodec {

    public static DispatcherConfig decode(JsonObject o) {
        String type = o.getString("type");
        switch (type) {
            case "eventbus":
                return DispatcherConfigEventbusImplCodec.decode(o);

            default:
                return null;
        }
    }

    public static JsonObject encode(DispatcherConfig x) {
        if (x instanceof DispatcherConfigEventbusImpl) {
            return DispatcherConfigEventbusImplCodec.encode((DispatcherConfigEventbusImpl) x);
        }

        return new JsonObject();
    }
}
