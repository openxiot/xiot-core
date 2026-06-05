package cn.geekcity.xiot.xcp.stanza.message;

import cn.geekcity.xiot.spec.notice.Notice;
import cn.geekcity.xiot.xcp.stanza.Stanza;
import cn.geekcity.xiot.xcp.stanza.StanzaType;

public abstract class Message<T extends Notice> extends Stanza {

    public static final String TOPIC = "topic";
    public static final String TYPE = "type";
    public static final String PAYLOAD = "payload";
    public static final String ID = "id";
    private final String id;
    private final String topic;
    private final String type;
    private final T payload;

    public Message(String id, String topic, String type, T payload) {
        super(StanzaType.MESSAGE);
        this.id = id;
        this.topic = topic;
        this.type = type;
        this.payload = payload;
    }

    public String id() {
        return id;
    }

    public String topic() {
        return topic;
    }

    public String type() {
        return type;
    }

    public T payload() {
        return payload;
    }
}