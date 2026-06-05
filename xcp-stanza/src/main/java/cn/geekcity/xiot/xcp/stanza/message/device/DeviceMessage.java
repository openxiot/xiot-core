package cn.geekcity.xiot.xcp.stanza.message.device;

import cn.geekcity.xiot.spec.notice.device.DeviceNotice;
import cn.geekcity.xiot.spec.notice.device.DeviceNoticeType;
import cn.geekcity.xiot.xcp.stanza.message.Message;

/**
 * @author ouyang
 */
public class DeviceMessage extends Message<DeviceNotice> {

    public static final String TOPIC = "urn:xiot:device";

    public DeviceMessage(String id, DeviceNoticeType type, DeviceNotice payload) {
        super(id, DeviceMessage.TOPIC, type.toString(), payload);
    }

    public DeviceNoticeType payloadType() {
        return DeviceNoticeType.of(this.type());
    }
}