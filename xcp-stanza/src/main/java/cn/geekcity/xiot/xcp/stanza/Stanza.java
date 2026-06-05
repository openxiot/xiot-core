package cn.geekcity.xiot.xcp.stanza;

/**
 * @author ouyang
 */
public abstract class Stanza {

    public static final String IQ = "iq";
    public static final String MESSAGE = "message";
    private final StanzaType stanzaType;

    public Stanza(StanzaType stanzaType) {
        this.stanzaType = stanzaType;
    }

    public StanzaType stanzaType() {
        return stanzaType;
    }
}