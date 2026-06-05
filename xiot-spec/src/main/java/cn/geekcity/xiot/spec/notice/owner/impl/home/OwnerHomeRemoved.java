package cn.geekcity.xiot.spec.notice.owner.impl.home;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;

public class OwnerHomeRemoved extends OwnerNotice {

    private final String homeId;

    public OwnerHomeRemoved(String homeId) {
        super();
        this.homeId = homeId;
    }

    public OwnerHomeRemoved(String appId, String ownerId, String userId, String homeId) {
        super(appId, ownerId, userId);
        this.homeId = homeId;
    }

    public OwnerHomeRemoved(Long timestamp, String appId, String ownerId, String userId, String homeId) {
        super(timestamp, appId, ownerId, userId);
        this.homeId = homeId;
    }

    public String homeId() {
        return homeId;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.HOME_REMOVED.toString();
    }
}
