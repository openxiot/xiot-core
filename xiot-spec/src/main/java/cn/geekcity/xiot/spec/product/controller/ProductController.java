package cn.geekcity.xiot.spec.product.controller;

import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.version.GenericVersion;

import java.util.Arrays;

// 产品控制页
public class ProductController {

    private String category;

    // 产品控制页类型：目前只有 web
    private String type;

    private Web web;

    // 产品控制页版本
    private GenericVersion version;

    // 支持的产品实例定义版本
    private Urn instance;

    private Lifecycle lifecycle;

    private Creator creator;

    private Updater updater;

    public String category() {
        return category;
    }

    public ProductController category(String category) {
        this.category = category;
        return this;
    }

    public String type() {
        return type;
    }

    public ProductController type(String type) {
        this.type = type;
        return this;
    }

    public GenericVersion version() {
        return version;
    }

    public ProductController version(GenericVersion version) {
        this.version = version;
        return this;
    }

    public Urn instance() {
        return instance;
    }

    public ProductController instance(Urn instanceType) {
        this.instance = instanceType;
        return this;
    }

    public ProductController instance(String type) {
        this.instance = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), type);
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ProductController lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public ProductController lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.of(lifecycle);
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public ProductController creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public ProductController updater(Updater updater) {
        this.updater = updater;
        return this;
    }

    public Web web() {
        return web;
    }

    public ProductController web(Web web) {
        this.web = web;
        return this;
    }

    public static class Web {
        // 格式：html 或 zip
        private String format;

        // 上传后的地址
        private String url;

        public String format() {
            return format;
        }

        public Web format(String format) {
            this.format = format;
            return this;
        }

        public String url() {
            return url;
        }

        public Web url(String url) {
            this.url = url;
            return this;
        }
    }
}
