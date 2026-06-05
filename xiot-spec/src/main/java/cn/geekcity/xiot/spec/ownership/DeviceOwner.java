package cn.geekcity.xiot.spec.ownership;

public class DeviceOwner {

    private String appId;
    private String ownerId;

    public DeviceOwner(String appId, String ownerId) {
        this.appId = appId;
        this.ownerId = ownerId;
    }

    public String appId() {
        return appId;
    }

    public DeviceOwner appId(String appId) {
        this.appId = appId;
        return this;
    }

    public String ownerId() {
        return ownerId;
    }

    public DeviceOwner ownerId(String ownerId) {
        this.ownerId = ownerId;
        return this;
    }
}
