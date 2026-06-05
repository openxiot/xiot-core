package cn.geekcity.xiot.spec.notice.device.impl;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public class DeviceChildrenRemoved extends DeviceNotice {

    private final String did;
    private List<String> children = new ArrayList<>();

    public DeviceChildrenRemoved(String did) {
        this(System.currentTimeMillis(), did);
    }

    public DeviceChildrenRemoved(Long timestamp, String did) {
        super(timestamp);
        this.did = did;
    }

    public String did() {
        return did;
    }

    public List<String> children() {
        return children;
    }

    public DeviceChildrenRemoved children(List<String> children) {
        this.children = children;
        return this;
    }

    @Override
    public String subType() {
        return DeviceNoticeType.CHILDREN_REMOVED.toString();
    }
}
