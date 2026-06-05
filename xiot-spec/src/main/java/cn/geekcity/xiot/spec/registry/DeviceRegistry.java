package cn.geekcity.xiot.spec.registry;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.registry.accesspoint.AccessPoint;
import cn.geekcity.xiot.spec.summary.Summary;

import java.util.Objects;

public class DeviceRegistry extends Device {

    private String accessKey;
    private AccessPoint accessPoint;
    private String accessProtocol;

    public DeviceRegistry(String did) {
        super(did);
    }

    public DeviceRegistry(String did, Summary summary) {
        super(did, summary);
    }

    public DeviceRegistry(String did, String accessKey, AccessPoint accessPoint, String accessProtocol) {
        this(did, null, accessKey, accessPoint, accessProtocol);
    }

    public DeviceRegistry(String did, Summary summary, String accessKey, AccessPoint accessPoint, String accessProtocol) {
        super(did, summary);
        this.accessKey = accessKey;
        this.accessPoint = accessPoint;
        this.accessProtocol = accessProtocol;
    }

    public boolean change(Summary summary, String accessKey, AccessPoint accessPoint, String accessProtocol) {
        boolean summaryChanged = false;

        if (this.summary != null) {
            summaryChanged = this.summary.change(summary);
        } else {
            if (summary != null) {
                this.summary = summary;
                summaryChanged = true;
            }
        }

        boolean accessKeyChanged = changeAccessKey(accessKey);
        boolean accessPointChanged = changeAccessPoint(accessPoint);
        boolean accessProtocolChanged = changeAccessProtocol(accessProtocol);

        return summaryChanged || accessKeyChanged || accessPointChanged || accessProtocolChanged;
    }

    public String accessKey() {
        return accessKey;
    }

    public DeviceRegistry accessKey(String accessKey) {
        this.accessKey = accessKey;
        return this;
    }

    public boolean changeAccessKey(String accessKey) {
        if (Objects.equals(this.accessKey, accessKey)) {
            return false;
        }

        this.accessKey = accessKey;
        return true;
    }

    public AccessPoint accessPoint() {
        return accessPoint;
    }

    public DeviceRegistry accessPoint(AccessPoint accessPoint) {
        this.accessPoint = accessPoint;
        return this;
    }

    public String accessProtocol() {
        return accessProtocol;
    }

    public DeviceRegistry accessProtocol(String accessProtocol) {
        this.accessProtocol = accessProtocol;
        return this;
    }

    public boolean changeAccessPoint(AccessPoint accessPoint) {
        if (Objects.equals(this.accessPoint, accessPoint)) {
            return false;
        }

        this.accessPoint = accessPoint;
        return true;
    }

    public boolean changeAccessProtocol(String accessProtocol) {
        if (Objects.equals(this.accessProtocol, accessProtocol)) {
            return false;
        }

        this.accessProtocol = accessProtocol;
        return true;
    }
}
