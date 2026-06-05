package cn.geekcity.xiot.xcp.stanza.codec.generic.impl;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.message.Message;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public interface MessageCodec {

    /**
     * encode notice to JsonObject
     * @param message message
     * @return JsonObject
     */
    JSONObject encode(Message<? extends Notice> message);

    /**
     * decode JsonObject to notice
     * @param id message id
     * @param type message payload type
     * @param payload message payload
     * @return Notice
     */
    Message<? extends Notice> decode(String id, String type, JSONObject payload);
}