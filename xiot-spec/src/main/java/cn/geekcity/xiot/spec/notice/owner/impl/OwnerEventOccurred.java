package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.operation.EventOperation;

/**
 * @author ouyang
 */
public class OwnerEventOccurred extends OwnerNotice {

    private final EventOperation event;

    public OwnerEventOccurred(String appId, String ownerId, String userId, EventOperation event) {
        super(appId, ownerId, userId);
        this.event = event;
    }

    public OwnerEventOccurred(Long timestamp, String appId, String ownerId, String userId, EventOperation event) {
        super(timestamp, appId, ownerId, userId);
        this.event = event;
    }

    public EventOperation event() {
        return event;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.DEVICE_EVENT_OCCURRED.toString();
    }

}
