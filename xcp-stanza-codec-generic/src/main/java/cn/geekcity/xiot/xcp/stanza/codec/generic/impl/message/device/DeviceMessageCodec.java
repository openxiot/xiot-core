package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.message.device;

import cn.geekcity.xiot.spec.codec.generic.notice.DeviceNoticeCodec;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.MessageCodec;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.stanza.message.device.DeviceMessage;
import org.json.JSONObject;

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