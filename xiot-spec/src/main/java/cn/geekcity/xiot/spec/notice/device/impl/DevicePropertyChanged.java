package cn.geekcity.xiot.spec.notice.device.impl;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.spec.operation.PropertyOperation;

/**
 * @author ouyang
 */
public class DevicePropertyChanged extends DeviceNotice {

    private final PropertyOperation property;

    public DevicePropertyChanged(PropertyOperation property) {
        this(System.currentTimeMillis(), property);
    }

    public DevicePropertyChanged(Long timestamp, PropertyOperation property) {
        super(timestamp);
        this.property = property;
    }

    public PropertyOperation property() {
        return property;
    }

    @Override
    public String subType() {
        return DeviceNoticeType.PROPERTY_CHANGED.toString();
    }
}