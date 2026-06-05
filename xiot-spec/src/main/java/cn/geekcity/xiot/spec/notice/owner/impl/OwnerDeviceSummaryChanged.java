package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.summary.Summary;

/**
 * @author ouyang
 */
public class OwnerDeviceSummaryChanged extends OwnerNotice {

    private final String did;
    private final Summary summary;

    public OwnerDeviceSummaryChanged(String appId, String ownerId, String userId, String did, Summary summary) {
        super(appId, ownerId, userId);
        this.did = did;
        this.summary = summary;
    }

    public OwnerDeviceSummaryChanged(Long timestamp, String appId, String ownerId, String userId, String did, Summary summary) {
        super(timestamp, appId, ownerId, userId);
        this.did = did;
        this.summary = summary;
    }

    public String did() {
        return did;
    }

    public Summary summary() {
        return summary;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.DEVICE_SUMMARY_CHANGED.toString();
    }
}
