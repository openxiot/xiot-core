package cn.geekcity.xiot.spec.notice.owner.impl;

import cn.geekcity.xiot.spec.notice.owner.OwnerNotice;
import cn.geekcity.xiot.spec.notice.owner.OwnerNoticeType;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.where.Somewhere;

/**
 * @author ouyang
 */
public class OwnerDeviceAdded extends OwnerNotice {

    private final String did;
    private final Summary summary;
    private final Somewhere somewhere;

    public OwnerDeviceAdded(String appId, String ownerId, String userId, String did, Summary summary, Somewhere somewhere) {
        super(appId, ownerId, userId);
        this.did = did;
        this.summary = summary;
        this.somewhere = somewhere;
    }

    public OwnerDeviceAdded(Long timestamp, String appId, String ownerId, String userId, String did, Summary summary, Somewhere somewhere) {
        super(timestamp, appId, ownerId, userId);
        this.did = did;
        this.summary = summary;
        this.somewhere = somewhere;
    }

    public String did() {
        return did;
    }

    public Summary summary() {
        return summary;
    }

    public Somewhere somewhere() {
        return somewhere;
    }

    @Override
    public String subType() {
        return OwnerNoticeType.DEVICE_ADDED.toString();
    }
}
