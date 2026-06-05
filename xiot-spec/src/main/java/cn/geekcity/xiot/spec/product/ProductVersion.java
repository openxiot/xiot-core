package cn.geekcity.xiot.spec.product;

import cn.geekcity.xiot.spec.definition.urn.DeviceType;
import cn.geekcity.xiot.spec.instance.DeviceInstance;
import cn.geekcity.xiot.spec.lifecycle.Lifecycle;
import cn.geekcity.xiot.spec.timestamp.UpsertTime;

public class ProductVersion extends UpsertTime {

    private int version;
    private Lifecycle lifecycle;
    private String productId;
    private DeviceType type;
    private DeviceInstance instance;
    private String ltpk;
    private String ltsk;
    private String seed;

    public String productId() {
        return productId;
    }

    public ProductVersion productId(String productId) {
        this.productId = productId;
        return this;
    }

    public int version() {
        return version;
    }

    public ProductVersion version(int version) {
        this.version = version;
        return this;
    }

    public DeviceType type() {
        return type;
    }

    public ProductVersion type(String type) {
        this.type = new DeviceType(type);
        return this;
    }

    public ProductVersion type(DeviceType type) {
        this.type = type;
        return this;
    }

    public String ltsk() {
        return ltsk;
    }

    public ProductVersion ltsk(String ltsk) {
        this.ltsk = ltsk;
        return this;
    }

    public String ltpk() {
        return ltpk;
    }

    public ProductVersion ltpk(String ltpk) {
        this.ltpk = ltpk;
        return this;
    }

    public String seed() {
        return seed;
    }

    public ProductVersion seed(String seed) {
        this.seed = seed;
        return this;
    }

    public DeviceInstance instance() {
        return instance;
    }

    public ProductVersion instance(DeviceInstance instance) {
        this.instance = instance;
        return this;
    }

    public Lifecycle lifecycle() {
        return lifecycle;
    }

    public ProductVersion lifecycle(Lifecycle lifecycle) {
        this.lifecycle = lifecycle;
        return this;
    }
}
