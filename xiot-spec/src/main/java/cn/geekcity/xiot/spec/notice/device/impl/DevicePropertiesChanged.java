package cn.geekcity.xiot.spec.notice.device.impl;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.spec.operation.PropertyOperation;

import java.util.List;

/**
 * @author ouyang
 */
public class DevicePropertiesChanged extends DeviceNotice {

    private final List<PropertyOperation> properties;

    public DevicePropertiesChanged(List<PropertyOperation> properties) {
        this(System.currentTimeMillis(), properties);
    }

    public DevicePropertiesChanged(Long timestamp, List<PropertyOperation> properties) {
        super(timestamp);
        this.properties = properties;
    }

    public List<PropertyOperation> properties() {
        return properties;
    }

    @Override
    public String subType() {
        return DeviceNoticeType.PROPERTIES_CHANGED.toString();
    }
}