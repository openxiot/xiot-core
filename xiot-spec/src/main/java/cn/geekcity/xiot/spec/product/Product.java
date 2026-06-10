package cn.geekcity.xiot.spec.product;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;

import java.util.List;

public class Product {

    private String id;
    private String organization;
    private String model;
    private Urn template;
    private String icon;
    private String name;
    private List<String> upgrade;
    private String protocol;
    private Lifecycle lifecycle;
    private List<String> naming;
    private Creator creator;
    private Updater updater;

    public String id() {
        return id;
    }

    public Product id(String id) {
        this.id = id;
        return this;
    }

    public String organization() {
        return organization;
    }

    public Product organization(String group) {
        this.organization = group;
        return this;
    }


    public String model() {
        return model;
    }

    public Product model(String model) {
        this.model = model;
        return this;
    }

    public Urn template() {
        return template;
    }

    public Product template(Urn template) {
        this.template = template;
        return this;
    }

    public String icon() {
        return icon;
    }

    public Product icon(String icon) {
        this.icon = icon;
        return this;
    }

    public Product name(String name) {
        this.name = name;
        return this;
    }

    public String name() {
        return name;
    }

    public List<String> upgrade() {
        return upgrade;
    }

    public Product upgrade(List<String> upgrade) {
        this.upgrade = upgrade;
        return this;
    }

    public String protocol() {
        return protocol;
    }

    public Product protocol(String protocol) {
        this.protocol = protocol;
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public Product lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public Product lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.fromString(lifecycle);
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public Product creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public Product updater(Updater updater) {
        this.updater = updater;
        return this;
    }

    public List<String> naming() {
        return naming;
    }

    public Product naming(List<String> naming) {
        this.naming = naming;
        return this;
    }
}
