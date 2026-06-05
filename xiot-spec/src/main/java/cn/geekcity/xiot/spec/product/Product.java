package cn.geekcity.xiot.spec.product;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.lifecycle.ObjectWithLifecycle;
import cn.geekcity.xiot.spec.timestamp.UpsertTime;

import java.util.ArrayList;
import java.util.List;

public class Product extends UpsertTime {

    private String id;
    private String name;
    private String icon;
    private String model;
    private Urn template;
    private String organization;
    private String key;
    private String cert;
    private String protocol;
    private String createBy;
    private String updateBy;
    private List<ObjectWithLifecycle<Integer>> versions = new ArrayList<>();

    public String id() {
        return id;
    }

    public Product id(String id) {
        this.id = id;
        return this;
    }

    public List<ObjectWithLifecycle<Integer>> versions() {
        return versions;
    }

    public Product versions(List<ObjectWithLifecycle<Integer>> versions) {
        this.versions = versions;
        return this;
    }

    public String name() {
        return name;
    }

    public Urn template() {
        return template;
    }

    public Product template(Urn template) {
        this.template = template;
        return this;
    }

    public Product name(String name) {
        this.name = name;
        return this;
    }

    public String icon() {
        return icon;
    }

    public Product icon(String icon) {
        this.icon = icon;
        return this;
    }

    public String model() {
        return model;
    }

    public Product model(String model) {
        this.model = model;
        return this;
    }

    public String organization() {
        return organization;
    }

    public Product organization(String group) {
        this.organization = group;
        return this;
    }

    public String key() {
        return key;
    }

    public Product key(String key) {
        this.key = key;
        return this;
    }

    public String cert() {
        return cert;
    }

    public Product cert(String cert) {
        this.cert = cert;
        return this;
    }

    public String createBy() {
        return createBy;
    }

    public Product createBy(String createBy) {
        this.createBy = createBy;
        return this;
    }

    public String updateBy() {
        return updateBy;
    }

    public Product updateBy(String updateBy) {
        this.updateBy = updateBy;
        return this;
    }

    public String protocol() {
        return protocol;
    }

    public Product protocol(String protocol) {
        this.protocol = protocol;
        return this;
    }
}
