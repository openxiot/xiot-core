package cn.geekcity.xiot.spec.product.wizard;

import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;

import java.util.List;

// 产品配网向导
public class ProductWizard {

    private List<Step> steps;
    private Lifecycle lifecycle;
    private Creator creator;
    private Updater updater;

    public List<Step> steps() {
        return steps;
    }

    public ProductWizard steps(List<Step> steps) {
        this.steps = steps;
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ProductWizard lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public ProductWizard lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.fromString(lifecycle);
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public ProductWizard creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public ProductWizard updater(Updater updater) {
        this.updater = updater;
        return this;
    }

    public static class Step {
        private int index;
        private String image;
        private String description;

        public int index() {
            return index;
        }

        public Step index(int index) {
            this.index = index;
            return this;
        }

        public String image() {
            return image;
        }

        public Step image(String image) {
            this.image = image;
            return this;
        }

        public String description() {
            return description;
        }

        public Step description(String description) {
            this.description = description;
            return this;
        }
    }
}
