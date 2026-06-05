package cn.geekcity.xiot.spec.codec.fastjson.app.event;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverEventbusImpl;
import com.alibaba.fastjson.JSONObject;

public class EventReceiverEventbusImplCodec {

    public static EventReceiver decode(JSONObject o) {
        return new EventReceiverEventbusImpl(o.getString("address"));
    }

    public static JSONObject encode(EventReceiverEventbusImpl e) {
        return new JSONObject().fluentPut("address", e.address());
    }
}
