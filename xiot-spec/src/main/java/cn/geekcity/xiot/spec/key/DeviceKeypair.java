package cn.geekcity.xiot.spec.key;

public class DeviceKeypair {

    private String did;
    private String ltpk;
    private String ltsk;
    private String seed;
    private String productId;

    public DeviceKeypair(String did, String ltpk, String ltsk, String seed, String productId) {
        this.did = did;
        this.ltpk = ltpk;
        this.ltsk = ltsk;
        this.seed = seed;
        this.productId = productId;
    }

    public String did() {
        return did;
    }

    public DeviceKeypair did(String did) {
        this.did = did;
        return this;
    }

    public String ltpk() {
        return ltpk;
    }

    public DeviceKeypair ltpk(String ltpk) {
        this.ltpk = ltpk;
        return this;
    }

    public String ltsk() {
        return ltsk;
    }

    public DeviceKeypair ltsk(String ltsk) {
        this.ltsk = ltsk;
        return this;
    }

    public String seed() {
        return seed;
    }

    public DeviceKeypair seed(String seed) {
        this.seed = seed;
        return this;
    }

    public String productId() {
        return productId;
    }

    public DeviceKeypair productId(String productId) {
        this.productId = productId;
        return this;
    }
}
