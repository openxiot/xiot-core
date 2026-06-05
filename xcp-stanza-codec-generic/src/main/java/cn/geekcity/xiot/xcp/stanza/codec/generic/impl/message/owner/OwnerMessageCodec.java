package cn.geekcity.xiot.xcp.stanza.codec.generic.impl.message.owner;

import cn.geekcity.xiot.spec.codec.generic.notice.OwnerNoticeCodec;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.MessageCodec;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.stanza.message.owner.OwnerMessage;
import org.json.JSONObject;

public class OwnerMessageCodec implements MessageCodec {

    private static final OwnerNoticeCodec payloadCodec = new OwnerNoticeCodec();

    @Override
    public JSONObject encode(Message<? extends Notice> message) {
        OwnerMessage ownerMessage = (OwnerMessage) message;
        return payloadCodec.encode(ownerMessage.payload());
    }

    @Override
    public Message<? extends Notice> decode(String id, String type, JSONObject payload) {
        return new OwnerMessage(id, OwnerNoticeType.of(type), payloadCodec.decode(type, payload));
    }
}
