package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;

/**
 * @author ouyang
 */
@Deprecated
public class OwnershipTaken extends OwnerNotice {

    private final String did;

    public OwnershipTaken(String appId, String ownerId, String userId, String did) {
        super(appId, ownerId, userId);
        this.did = did;
    }

    public OwnershipTaken(Long timestamp, String appId, String ownerId, String userId, String did) {
        super(timestamp, appId, ownerId, userId);
        this.did = did;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.OWNERSHIP_TAKEN.toString();
    }

    public String did() {
        return did;
    }
}
