package cn.geekcity.xiot.xcp.stanza.codec.vertx.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import io.vertx.core.json.JsonObject;

public interface MessageCodec {

    JsonObject encode(Message<? extends Notice> message);

    Message<? extends Notice> decode(String id, String type, JsonObject payload);
}