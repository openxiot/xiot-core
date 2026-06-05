package cn.geekcity.xiot.spec.key;

public class AccessKey {

    private String did;
    private String key;

    public AccessKey(String did, String key) {
        this.did = did;
        this.key = key;
    }

    public String did() {
        return did;
    }

    public AccessKey did(String did) {
        this.did = did;
        return this;
    }

    public String key() {
        return key;
    }

    public AccessKey key(String key) {
        this.key = key;
        return this;
    }
}
