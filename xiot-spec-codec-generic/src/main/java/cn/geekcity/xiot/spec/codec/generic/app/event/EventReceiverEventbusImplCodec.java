package cn.geekcity.xiot.spec.codec.generic.app.event;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverEventbusImpl;
import org.json.JSONObject;

public class EventReceiverEventbusImplCodec {

    public static EventReceiver decode(JSONObject o) {
        return new EventReceiverEventbusImpl(o.optString("address", null));
    }

    public static JSONObject encode(EventReceiverEventbusImpl e) {
        return new JSONObject().put("address", e.address());
    }
}
