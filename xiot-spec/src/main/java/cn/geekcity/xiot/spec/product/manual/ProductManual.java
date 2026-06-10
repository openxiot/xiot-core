package cn.geekcity.xiot.spec.product.manual;

import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;

import java.util.List;

// 产品手册
public class ProductManual {

    private List<Page> pages;
    private Lifecycle lifecycle;
    private Creator creator;
    private Updater updater;

    public List<Page> pages() {
        return pages;
    }

    public ProductManual pages(List<Page> steps) {
        this.pages = steps;
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ProductManual lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public ProductManual lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.fromString(lifecycle);
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public ProductManual creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public ProductManual updater(Updater updater) {
        this.updater = updater;
        return this;
    }

    public static class Page {
        private int index;
        private String url;

        public int index() {
            return index;
        }

        public Page index(int index) {
            this.index = index;
            return this;
        }

        public String url() {
            return url;
        }

        public Page url(String url) {
            this.url = url;
            return this;
        }
    }
}
