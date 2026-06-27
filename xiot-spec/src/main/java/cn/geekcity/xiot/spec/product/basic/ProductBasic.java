package cn.geekcity.xiot.spec.product.basic;

import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;
import cn.geekcity.xiot.spec.name.LocalizedName;

import java.util.ArrayList;
import java.util.List;

public class ProductBasic {

    private String id;
    private String organization;
    private String model;
    private Urn template;
    private String icon;
    private LocalizedName name = new LocalizedName();
    private List<LocalizedName> alias = new ArrayList<>();
    private List<String> upgrade;
    private String protocol;
    private Lifecycle lifecycle;
    private List<String> naming;
    private Creator creator;
    private Updater updater;

    public String id() {
        return id;
    }

    public ProductBasic id(String id) {
        this.id = id;
        return this;
    }

    public String organization() {
        return organization;
    }

    public ProductBasic organization(String group) {
        this.organization = group;
        return this;
    }

    public String model() {
        return model;
    }

    public ProductBasic model(String model) {
        this.model = model;
        return this;
    }

    public Urn template() {
        return template;
    }

    public ProductBasic template(Urn template) {
        this.template = template;
        return this;
    }

    public String icon() {
        return icon;
    }

    public ProductBasic icon(String icon) {
        this.icon = icon;
        return this;
    }

    public ProductBasic name(LocalizedName name) {
        this.name = name;
        return this;
    }

    public LocalizedName name() {
        return name;
    }

    public List<String> upgrade() {
        return upgrade;
    }

    public ProductBasic upgrade(List<String> upgrade) {
        this.upgrade = upgrade;
        return this;
    }

    public String protocol() {
        return protocol;
    }

    public ProductBasic protocol(String protocol) {
        this.protocol = protocol;
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ProductBasic lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public ProductBasic lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.of(lifecycle);
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public ProductBasic creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public ProductBasic updater(Updater updater) {
        this.updater = updater;
        return this;
    }

    public List<String> naming() {
        return naming;
    }

    public ProductBasic naming(List<String> naming) {
        this.naming = naming;
        return this;
    }

    public List<LocalizedName> alias() {
        return alias;
    }

    public ProductBasic alias(List<LocalizedName> alias) {
        this.alias = alias;
        return this;
    }
}
