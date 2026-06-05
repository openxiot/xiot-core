package cn.geekcity.xiot.spec.codec.fastjson.app.event;

import cn.geekcity.xiot.spec.app.event.EventReceiver;
import cn.geekcity.xiot.spec.app.event.impl.EventReceiverKafkaImpl;
import com.alibaba.fastjson.JSONObject;

public class EventReceiverKafkaImplCodec {

    public static EventReceiver decode(JSONObject o) {
        return new EventReceiverKafkaImpl(
                o.getString("topic"),
                o.getString("bootstrapServers")
        );
    }

    public static JSONObject encode(EventReceiverKafkaImpl e) {
        return new JSONObject()
                .fluentPut("topic", e.topic())
                .fluentPut("bootstrapServers", e.bootstrapServers());
    }
}
