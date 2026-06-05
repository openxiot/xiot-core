package cn.geekcity.xiot.spec.codec.fastjson.app.event;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverHttpImpl;
import com.alibaba.fastjson.JSONObject;

public class EventReceiverHttpImplCodec {

    public static EventReceiver decode(JSONObject o) {
        return new EventReceiverHttpImpl(o.getString("url"));
    }

    public static JSONObject encode(EventReceiverHttpImpl e) {
        return new JSONObject().fluentPut("url", e.url());
    }
}
