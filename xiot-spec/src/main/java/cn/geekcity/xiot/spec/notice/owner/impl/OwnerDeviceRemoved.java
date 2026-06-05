package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;

/**
 * @author ouyang
 */
public class OwnerDeviceRemoved extends OwnerNotice {

    private final String did;

    public OwnerDeviceRemoved(String appId, String ownerId, String userId, String did) {
        super(appId, ownerId, userId);
        this.did = did;
    }

    public OwnerDeviceRemoved(Long timestamp, String appId, String ownerId, String userId, String did) {
        super(timestamp, appId, ownerId, userId);
        this.did = did;
    }

    public String did() {
        return did;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.DEVICE_REMOVED.toString();
    }
}
