package cn.geekcity.xiot.spec.notice.device;

import cn.geekcity.xiot.spec.notice.Notice;

/**
 * @author ouyang
 */
public abstract class DeviceNotice extends Notice {

    public DeviceNotice(Long timestamp) {
        super(timestamp);
    }

    @Override
    public String mainType() {
        return "device";
    }
}
