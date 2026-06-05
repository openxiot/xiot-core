package cn.geekcity.xiot.spec.codec.vertx.app.event.impl;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverKafkaImpl;
import io.vertx.core.json.JsonObject;

public class EventReceiverKafkaImplCodec {

    public static EventReceiver decode(JsonObject o) {
        return new EventReceiverKafkaImpl(
                o.getString("topic", null),
                o.getString("bootstrapServers", null)
        );
    }

    public static JsonObject encode(EventReceiverKafkaImpl e) {
        return new JsonObject()
                .put("topic", e.topic())
                .put("bootstrapServers", e.bootstrapServers());
    }
}
