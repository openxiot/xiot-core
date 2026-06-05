package cn.geekcity.xiot.spec.codec.vertx.app.event;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverEventbusImpl;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverHttpImpl;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverKafkaImpl;
import cn.geekcity.xiot.spec.codec.vertx.app.event.impl.EventReceiverEventbusImplCodec;
import cn.geekcity.xiot.spec.codec.vertx.app.event.impl.EventReceiverHttpImplCodec;
import cn.geekcity.xiot.spec.codec.vertx.app.event.impl.EventReceiverKafkaImplCodec;
import io.vertx.core.json.JsonObject;

public class EventReceiverCodec {

    public static EventReceiver decode(JsonObject o) {
        String type = o.getString("type", "null");

        switch (type) {
            case "eventbus":
                return EventReceiverEventbusImplCodec.decode(o.getJsonObject("eventbus", new JsonObject()));

            case "http":
                return EventReceiverHttpImplCodec.decode(o.getJsonObject("http", new JsonObject()));

            case "kafka":
                return EventReceiverKafkaImplCodec.decode(o.getJsonObject("kafka", new JsonObject()));

            default:
                throw new IllegalArgumentException("EventReceiver Invalid: " + o.encode());
        }
    }

    public static JsonObject encode(EventReceiver eventReceiver) {
        JsonObject o = new JsonObject();
        o.put("type", eventReceiver.type().toString());

        if (eventReceiver instanceof EventReceiverEventbusImpl) {
            EventReceiverEventbusImpl e = (EventReceiverEventbusImpl) eventReceiver;
            o.put("eventbus", EventReceiverEventbusImplCodec.encode(e));
        } else if (eventReceiver instanceof EventReceiverHttpImpl) {
            EventReceiverHttpImpl e = (EventReceiverHttpImpl) eventReceiver;
            o.put("http", EventReceiverHttpImplCodec.encode(e));
        } else if (eventReceiver instanceof EventReceiverKafkaImpl) {
            EventReceiverKafkaImpl e = (EventReceiverKafkaImpl) eventReceiver;
            o.put("kafka", EventReceiverKafkaImplCodec.encode(e));
        }

        return o;
    }
}
