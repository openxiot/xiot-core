package cn.geekcity.xiot.xcp.stanza.codec.fastjson.impl;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.message.Message;

public interface MessageCodec {

    JSONObject encode(Message<? extends Notice> message);

    Message<? extends Notice> decode(String id, String type, JSONObject payload);
}