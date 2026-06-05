package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;

@Deprecated
public class OwnershipDisclaimed extends OwnerNotice {

    private final String did;

    public OwnershipDisclaimed(String appId, String ownerId, String userId, String did) {
        super(appId, ownerId, userId);
        this.did = did;
    }

    public OwnershipDisclaimed(Long timestamp, String appId, String ownerId, String userId, String did) {
        super(timestamp, appId, ownerId, userId);
        this.did = did;
    }

    public String did() {
        return did;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.OWNERSHIP_DISCLAIMED.toString();
    }
}
