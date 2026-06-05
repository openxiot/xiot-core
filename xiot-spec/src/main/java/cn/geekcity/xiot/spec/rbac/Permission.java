package cn.geekcity.xiot.spec.rbac;

public class Permission {

    private int id;
    private int parentId;
    private String text;
    private String code;
    private String remark;

    public Permission(int id, int parentId, String text, String code, String remark) {
        this.id = id;
        this.parentId = parentId;
        this.text = text;
        this.code = code;
        this.remark = remark;
    }

    public int id() {
        return id;
    }

    public Permission id(int id) {
        this.id = id;
        return this;
    }

    public int parentId() {
        return parentId;
    }

    public Permission parentId(int parentId) {
        this.parentId = parentId;
        return this;
    }

    public String text() {
        return text;
    }

    public Permission text(String text) {
        this.text = text;
        return this;
    }

    public String code() {
        return code;
    }

    public Permission code(String code) {
        this.code = code;
        return this;
    }

    public String remark() {
        return remark;
    }

    public Permission remark(String remark) {
        this.remark = remark;
        return this;
    }
}
