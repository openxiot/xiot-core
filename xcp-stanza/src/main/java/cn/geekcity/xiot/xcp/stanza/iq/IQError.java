package cn.geekcity.xiot.xcp.stanza.iq;

public class IQError extends IQ {

    public static final String STATUS = "status";
    public static final String DESCRIPTION = "description";

    private int status;
    private String description;

    public IQError(String id, int status, String description) {
        super(id, IQType.ERROR);
        this.status = status;
        this.description = description;
    }

    public int status() {
        return status;
    }

    public IQError status(int status) {
        this.status = status;
        return this;
    }

    public String description() {
        return description;
    }

    public IQError description(String description) {
        this.description = description;
        return this;
    }
}