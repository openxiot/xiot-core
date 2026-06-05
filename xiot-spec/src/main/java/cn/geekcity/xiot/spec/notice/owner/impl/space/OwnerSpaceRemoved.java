package cn.geekcity.xiot.spec.notice.owner.impl.space;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;

public class OwnerSpaceRemoved extends OwnerNotice {

    private final String spaceId;

    public OwnerSpaceRemoved(String spaceId) {
        super();
        this.spaceId = spaceId;
    }

    public OwnerSpaceRemoved(String appId, String ownerId, String userId, String spaceId) {
        super(appId, ownerId, userId);
        this.spaceId = spaceId;
    }

    public OwnerSpaceRemoved(Long timestamp, String appId, String ownerId, String userId, String spaceId) {
        super(timestamp, appId, ownerId, userId);
        this.spaceId = spaceId;
    }

    public String spaceId() {
        return spaceId;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.SPACE_REMOVED.toString();
    }
}
