package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.message.owner;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.notice.OwnerNoticeCodec;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl.MessageCodec;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.stanza.message.owner.OwnerMessage;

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
