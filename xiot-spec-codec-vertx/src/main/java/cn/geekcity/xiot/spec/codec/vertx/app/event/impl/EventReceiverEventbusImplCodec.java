package cn.geekcity.xiot.spec.codec.vertx.app.event.impl;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverEventbusImpl;
import io.vertx.core.json.JsonObject;

public class EventReceiverEventbusImplCodec {

    public static EventReceiver decode(JsonObject o) {
        return new EventReceiverEventbusImpl(o.getString("address", null));
    }

    public static JsonObject encode(EventReceiverEventbusImpl e) {
        return new JsonObject().put("address", e.address());
    }
}
