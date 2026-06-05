package cn.geekcity.xiot.spec.shadow;

/**
 * @author ouyang
 */
public class Shadow {

    private String did;
    private int siid;
    private int piid;
    private Object value;
    private int status;
    private String description;

    public Shadow(String did, int siid, int piid, Object value) {
        this.did = did;
        this.siid = siid;
        this.piid = piid;
        this.value = value;
    }

    public Shadow(int siid, int piid, Object value) {
        this("", siid, piid, value);
    }

    public String did() {
        return did;
    }

    public Shadow did(String did) {
        this.did = did;
        return this;
    }

    public int siid() {
        return siid;
    }

    public Shadow siid(int siid) {
        this.siid = siid;
        return this;
    }

    public int piid() {
        return piid;
    }

    public Shadow piid(int piid) {
        this.piid = piid;
        return this;
    }

    public Object value() {
        return value;
    }

    public Shadow value(Object value) {
        this.value = value;
        return this;
    }

    public int status() {
        return status;
    }

    public Shadow status(int status) {
        this.status = status;
        return this;
    }

    public String description() {
        return description;
    }

    public Shadow description(String description) {
        this.description = description;
        return this;
    }
}
