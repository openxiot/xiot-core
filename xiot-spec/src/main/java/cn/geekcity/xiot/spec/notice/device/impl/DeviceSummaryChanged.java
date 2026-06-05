package cn.geekcity.xiot.spec.notice.device.impl;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.spec.summary.Summary;

/**
 * @author ouyang
 */
public class DeviceSummaryChanged extends DeviceNotice {

    private final String did;
    private Summary summary;

    public DeviceSummaryChanged(String did) {
        this(System.currentTimeMillis(), did);
    }

    public DeviceSummaryChanged(Long timestamp, String did) {
        super(timestamp);
        this.did = did;
    }

    public String did() {
        return did;
    }

    public Summary summary() {
        return summary;
    }

    public DeviceSummaryChanged summary(Summary summary) {
        this.summary = summary;
        return this;
    }

    @Override
    public String subType() {
        return DeviceNoticeType.SUMMARY_CHANGED.toString();
    }
}
