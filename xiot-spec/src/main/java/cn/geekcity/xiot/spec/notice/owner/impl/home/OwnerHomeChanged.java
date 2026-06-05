package cn.geekcity.xiot.spec.notice.owner.impl.home;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.space.Space;

/**
 * @author ouyang
 */
public class OwnerHomeChanged extends OwnerNotice {

    private final Space home;

    public OwnerHomeChanged(Space home) {
        super();
        this.home = home;
    }

    public OwnerHomeChanged(String appId, String ownerId, String userId, Space home) {
        super(appId, ownerId, userId);
        this.home = home;
    }

    public OwnerHomeChanged(Long timestamp, String appId, String ownerId, String userId, Space home) {
        super(timestamp, appId, ownerId, userId);
        this.home = home;
    }

    public Space home() {
        return home;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.HOME_CHANGED.toString();
    }
}
