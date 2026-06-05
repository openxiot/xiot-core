package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.operation.PropertyOperation;

import java.util.List;

/**
 * @author ouyang
 */
public class OwnerPropertiesChanged extends OwnerNotice {

    private final List<PropertyOperation> properties;

    public OwnerPropertiesChanged(String appId, String ownerId, String userId, List<PropertyOperation> properties) {
        super(appId, ownerId, userId);
        this.properties = properties;
    }

    public OwnerPropertiesChanged(Long timestamp, String appId, String ownerId, String userId, List<PropertyOperation> properties) {
        super(timestamp, appId, ownerId, userId);
        this.properties = properties;
    }

    public List<PropertyOperation> properties() {
        return properties;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.DEVICE_PROPERTIES_CHANGED.toString();
    }
}
