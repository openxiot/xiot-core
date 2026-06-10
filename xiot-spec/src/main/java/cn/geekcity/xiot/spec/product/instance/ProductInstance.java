package cn.geekcity.xiot.spec.product.instance;
import cn.geekcity.xiot.spec.by.Creator;
import cn.geekcity.xiot.spec.by.Updater;
import cn.geekcity.xiot.spec.definition.urn.Urn;
import cn.geekcity.xiot.spec.definition.urn.UrnType;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;

import java.util.Arrays;

// 产品功能版本
public class ProductInstance {

    private Urn type;
    private Lifecycle lifecycle;
    private Creator creator;
    private Updater updater;

    public Urn type() {
        return type;
    }

    public ProductInstance type(Urn type) {
        this.type = type;
        return this;
    }

    public ProductInstance type(String type) {
        this.type = new Urn(Arrays.asList(UrnType.DEVICE, UrnType.GROUP), type);
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ProductInstance lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }

    public ProductInstance lifecycle(String lifecycle) {
        this.lifecycle = Lifecycle.fromString(lifecycle);
        return this;
    }

    public Creator creator() {
        return creator;
    }

    public ProductInstance creator(Creator creator) {
        this.creator = creator;
        return this;
    }

    public Updater updater() {
        return updater;
    }

    public ProductInstance updater(Updater updater) {
        this.updater = updater;
        return this;
    }
}
