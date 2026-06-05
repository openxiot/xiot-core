package cn.geekcity.xiot.spec.codec.generic.app.event;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverHttpImpl;
import org.json.JSONObject;

public class EventReceiverHttpImplCodec {

    public static EventReceiver decode(JSONObject o) {
        return new EventReceiverHttpImpl(o.optString("url", null));
    }

    public static JSONObject encode(EventReceiverHttpImpl e) {
        return new JSONObject().put("url", e.url());
    }
}
