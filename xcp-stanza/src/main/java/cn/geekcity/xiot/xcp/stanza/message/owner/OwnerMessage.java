package cn.geekcity.xiot.xcp.stanza.message.owner;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.xcp.stanza.message.Message;

/**
 * @author ouyang
 */
public class OwnerMessage extends Message<OwnerNotice> {

    public static final String TOPIC = "urn:xiot:owner";

    public OwnerMessage(String id, OwnerNoticeType type, OwnerNotice payload) {
        super(id, OwnerMessage.TOPIC, type.toString(), payload);
    }

    public OwnerNoticeType payloadType() {
        return OwnerNoticeType.of(this.type());
    }
}