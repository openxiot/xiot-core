package cn.geekcity.xiot.spec.notice.device.impl;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.spec.operation.EventOperation;

/**
 * @author ouyang
 */
public class DeviceEventOccurred extends DeviceNotice {

    private final EventOperation event;

    public DeviceEventOccurred(EventOperation event) {
        this(System.currentTimeMillis(), event);
    }

    public DeviceEventOccurred(Long timestamp, EventOperation event) {
        super(timestamp);
        this.event = event;
    }

    public EventOperation event() {
        return event;
    }

    @Override
    public String subType() {
        return DeviceNoticeType.EVENT_OCCURRED.toString();
    }
}