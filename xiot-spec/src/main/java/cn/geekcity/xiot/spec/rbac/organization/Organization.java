package cn.geekcity.xiot.spec.rbac.organization;

import java.util.ArrayList;
import java.util.List;

public class Organization {

    private String id;
    private String description;
    private List<Integer> roles = new ArrayList<>();

    public Organization(String id, String description, List<Integer> roles) {
        this.id = id;
        this.description = description;

        if (roles != null) {
            this.roles = roles;
        }
    }

    public String id() {
        return id;
    }

    public Organization id(String id) {
        this.id = id;
        return this;
    }

    public String description() {
        return description;
    }

    public Organization description(String description) {
        this.description = description;
        return this;
    }

    public List<Integer> roles() {
        return roles;
    }

    public Organization roles(List<Integer> roles) {
        this.roles = roles;
        return this;
    }
}
