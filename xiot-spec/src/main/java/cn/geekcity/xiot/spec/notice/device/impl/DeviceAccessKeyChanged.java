package cn.geekcity.xiot.spec.notice.device.impl;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;

/**
 * @author ouyang
 */
public class DeviceAccessKeyChanged extends DeviceNotice {

    private final String did;
    private final String key;

    public DeviceAccessKeyChanged(String did, String key) {
        this(System.currentTimeMillis(), did, key);
    }

    public DeviceAccessKeyChanged(Long timestamp, String did, String key) {
        super(timestamp);
        this.did = did;
        this.key = key;
    }

    public String did() {
        return did;
    }

    public String key() {
        return key;
    }

    @Override
    public String subType() {
        return DeviceNoticeType.ACCESSKEY_CHANGED.toString();
    }
}
