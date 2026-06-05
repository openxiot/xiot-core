package cn.geekcity.xiot.spec.notice.device.impl;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;

/**
 * @author ouyang
 */
public class DeviceRootInactive extends DeviceNotice {

    private final String did;

    public DeviceRootInactive(String did) {
        this(System.currentTimeMillis(), did);
    }

    public DeviceRootInactive(Long timestamp, String did) {
        super(timestamp);
        this.did = did;
    }

    public String did() {
        return did;
    }

    @Override
    public String subType() {
        return DeviceNoticeType.ROOT_INACTIVE.toString();
    }
}
