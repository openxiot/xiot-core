package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.where.Somewhere;

/**
 * @author ouyang
 */
public class OwnerDeviceSomewhereChanged extends OwnerNotice {

    private final String did;
    private final Somewhere somewhere;

    public OwnerDeviceSomewhereChanged(String appId, String ownerId, String userId, String did, Somewhere somewhere) {
        super(appId, ownerId, userId);
        this.did = did;
        this.somewhere = somewhere;
    }

    public OwnerDeviceSomewhereChanged(Long timestamp, String appId, String ownerId, String userId, String did, Somewhere somewhere) {
        super(timestamp, appId, ownerId, userId);
        this.did = did;
        this.somewhere = somewhere;
    }

    public String did() {
        return did;
    }

    public Somewhere somewhere() {
        return somewhere;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.DEVICE_SOMEWHERE_CHANGED.toString();
    }
}
