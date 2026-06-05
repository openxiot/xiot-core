package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.message.owner;

import cn.geekcity.xiot.spec.codec.vertx.notice.OwnerNoticeCodec;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.xcp.stanza.codec.vertx.impl.MessageCodec;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import cn.geekcity.xiot.xcp.stanza.message.owner.OwnerMessage;
import io.vertx.core.json.JsonObject;

public class OwnerMessageCodec implements MessageCodec {

    private static final OwnerNoticeCodec payloadCodec = new OwnerNoticeCodec();

    @Override
    public JsonObject encode(Message<? extends Notice> message) {
        OwnerMessage ownerMessage = (OwnerMessage) message;
        return payloadCodec.encode(ownerMessage.payload());
    }

    @Override
    public Message<? extends Notice> decode(String id, String type, JsonObject payload) {
        return new OwnerMessage(id, OwnerNoticeType.of(type), payloadCodec.decode(type, payload));
    }
}
