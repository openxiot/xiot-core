package cn.geekcity.xiot.xcp.stanza.iq;

import cn.geekcity.xiot.xcp.stanza.StanzaType;
import cn.geekcity.xiot.xcp.stanza.Stanza;

public abstract class IQ extends Stanza {

    public static final String TYPE = "type";
    public static final String METHOD = "method";
    public static final String CONTENT = "content";
    public static final String ID = "id";
    private final String id;
    private final IQType type;
    private Object content;

    public IQ(String id, IQType type) {
        super(StanzaType.IQ);
        this.id = id;
        this.type = type;
    }

    public String id() {
        return id;
    }

    public IQType type() {
        return type;
    }

    public Object content() {
        return content;
    }

    public IQ content(Object content) {
        this.content = content;
        return this;
    }
}