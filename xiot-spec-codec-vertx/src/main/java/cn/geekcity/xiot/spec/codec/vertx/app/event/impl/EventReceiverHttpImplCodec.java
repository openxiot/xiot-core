package cn.geekcity.xiot.spec.codec.vertx.app.event.impl;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverHttpImpl;
import io.vertx.core.json.JsonObject;

public class EventReceiverHttpImplCodec {

    public static EventReceiver decode(JsonObject o) {
        return new EventReceiverHttpImpl(o.getString("url", null));
    }

    public static JsonObject encode(EventReceiverHttpImpl e) {
        return new JsonObject().put("url", e.url());
    }
}
