package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.message.device;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.notice.DeviceNoticeCodec;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.MessageCodec;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.stanza.message.device.DeviceMessage;

public class DeviceMessageCodec implements MessageCodec {

    private static final DeviceNoticeCodec payloadCodec = new DeviceNoticeCodec();

    @Override
    public JSONObject encode(Message<? extends Notice> message) {
        DeviceMessage event = (DeviceMessage) message;
        return payloadCodec.encode(event.payload());
    }

    @Override
    public Message<? extends Notice> decode(String id, String type, JSONObject payload) {
        return new DeviceMessage(id, DeviceNoticeType.of(type), payloadCodec.decode(type, payload));
    }
}