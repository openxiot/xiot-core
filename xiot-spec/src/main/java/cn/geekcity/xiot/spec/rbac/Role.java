package cn.geekcity.xiot.spec.rbac;

import java.util.List;

public class Role {

    private int id;
    private int parentId;
    private String text;
    private String code;
    private List<Integer> permissions;

    public Role(int id, int parentId, String text, String code, List<Integer> permissions) {
        this.id = id;
        this.parentId = parentId;
        this.text = text;
        this.code = code;
        this.permissions = permissions;
    }

    public int id() {
        return id;
    }

    public Role id(int id) {
        this.id = id;
        return this;
    }

    public int parentId() {
        return parentId;
    }

    public Role parentId(int parentId) {
        this.parentId = parentId;
        return this;
    }

    public String text() {
        return text;
    }

    public Role text(String text) {
        this.text = text;
        return this;
    }

    public String code() {
        return code;
    }

    public Role code(String code) {
        this.code = code;
        return this;
    }

    public List<Integer> permissions() {
        return permissions;
    }

    public Role permissions(List<Integer> permissions) {
        this.permissions = permissions;
        return this;
    }
}
