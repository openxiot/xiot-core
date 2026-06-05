package cn.geekcity.xiot.spec.codec.generic.app.event;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverKafkaImpl;
import org.json.JSONObject;

public class EventReceiverKafkaImplCodec {

    public static EventReceiver decode(JSONObject o) {
        return new EventReceiverKafkaImpl(
                o.optString("topic", null),
                o.optString("bootstrapServers", null)
        );
    }

    public static JSONObject encode(EventReceiverKafkaImpl e) {
        return new JSONObject()
                .put("topic", e.topic())
                .put("bootstrapServers", e.bootstrapServers());
    }
}
