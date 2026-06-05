package cn.geekcity.xiot.spec.notice.device.impl;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public class DeviceRootActive extends DeviceNotice {

    private final String did;
    private List<Device> children = new ArrayList<>();

    public DeviceRootActive(String did) {
        this(System.currentTimeMillis(), did);
    }

    public DeviceRootActive(Long timestamp, String did) {
        super(timestamp);
        this.did = did;
    }

    public String did() {
        return did;
    }

    public List<Device> children() {
        return children;
    }

    public DeviceRootActive children(List<Device> children) {
        this.children = children;
        return this;
    }

    @Override
    public String subType() {
        return DeviceNoticeType.ROOT_ACTIVE.toString();
    }
}
