package cn.geekcity.xiot.xcp.stanza.iq;

public class IQResult extends IQ {

    private String method;

    public IQResult(String id, String method) {
        super(id, IQType.RESULT);
        this.method = method;
    }

    public IQResult(String id, String method, Object content) {
        super(id, IQType.RESULT);
        this.method = method;
        this.content(content);
    }

    public String method() {
        return method;
    }

    public IQ method(String method) {
        this.method = method;
        return this;
    }
}