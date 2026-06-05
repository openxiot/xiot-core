package cn.geekcity.xiot.spec.notice.owner.impl.home;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.space.Space;

/**
 * @author ouyang
 */
public class OwnerHomeAdded extends OwnerNotice {

    private final Space home;

    public OwnerHomeAdded(Space home) {
        super();
        this.home = home;
    }

    public OwnerHomeAdded(String appId, String ownerId, String userId, Space home) {
        super(appId, ownerId, userId);
        this.home = home;
    }

    public OwnerHomeAdded(Long timestamp, String appId, String ownerId, String userId, Space home) {
        super(timestamp, appId, ownerId, userId);
        this.home = home;
    }

    public Space home() {
        return home;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.HOME_ADDED.toString();
    }
}
