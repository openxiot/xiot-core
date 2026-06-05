package cn.geekcity.xiot.xcp.stanza.iq;

public class IQQuery extends IQ {

    private String method;

    public IQQuery(String id, String method) {
        super(id, IQType.QUERY);
        this.method = method;
    }

    public IQQuery(String id, String method, Object content) {
        super(id, IQType.QUERY);
        this.method = method;
        super.content(content);
    }

    public String method() {
        return method;
    }

    public IQ method(String method) {
        this.method = method;
        return this;
    }

    public IQError error(int status, String description) {
        return new IQError(this.id(), status, description);
    }
}