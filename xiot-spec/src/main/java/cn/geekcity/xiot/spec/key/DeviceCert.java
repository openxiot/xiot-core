package cn.geekcity.xiot.spec.key;

public class DeviceCert {

    private String productId;
    private String serialNumber;
    private String key;
    private String cert;

    public DeviceCert(String productId, String serialNumber, String key, String cert) {
        this.productId = productId;
        this.serialNumber = serialNumber;
        this.key = key;
        this.cert = cert;
    }

    public String serialNumber() {
        return serialNumber;
    }

    public DeviceCert serialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
        return this;
    }

    public String key() {
        return key;
    }

    public DeviceCert key(String key) {
        this.key = key;
        return this;
    }

    public String cert() {
        return cert;
    }

    public DeviceCert cert(String cert) {
        this.cert = cert;
        return this;
    }

    public String productId() {
        return productId;
    }

    public DeviceCert productId(String productId) {
        this.productId = productId;
        return this;
    }
}
