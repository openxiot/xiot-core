package cn.geekcity.xiot.spec.codec.generic.app.event;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverEventbusImpl;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverHttpImpl;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverKafkaImpl;
import org.json.JSONObject;

public class EventReceiverCodec {

    public static EventReceiver decode(JSONObject o) {
        String type = o.optString("type", "null");

        switch (type) {
            case "eventbus":
                return EventReceiverEventbusImplCodec.decode(o.optJSONObject("eventbus"));

            case "http":
                return EventReceiverHttpImplCodec.decode(o.optJSONObject("http"));

            case "kafka":
                return EventReceiverKafkaImplCodec.decode(o.optJSONObject("kafka"));

            default:
                throw new IllegalArgumentException("EventReceiver Invalid: " + o);
        }
    }

    public static JSONObject encode(EventReceiver eventReceiver) {
        JSONObject o = new JSONObject();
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
