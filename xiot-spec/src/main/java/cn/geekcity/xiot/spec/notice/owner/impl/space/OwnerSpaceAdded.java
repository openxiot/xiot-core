package cn.geekcity.xiot.spec.notice.owner.impl.space;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.space.Space;

/**
 * @author ouyang
 */
public class OwnerSpaceAdded extends OwnerNotice {

    private final Space space;

    public OwnerSpaceAdded(Space space) {
        super();
        this.space = space;
    }

    public OwnerSpaceAdded(String appId, String ownerId, String userId, Space space) {
        super(appId, ownerId, userId);
        this.space = space;
    }

    public OwnerSpaceAdded(Long timestamp, String appId, String ownerId, String userId, Space space) {
        super(timestamp, appId, ownerId, userId);
        this.space = space;
    }

    public Space space() {
        return space;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.SPACE_ADDED.toString();
    }
}
