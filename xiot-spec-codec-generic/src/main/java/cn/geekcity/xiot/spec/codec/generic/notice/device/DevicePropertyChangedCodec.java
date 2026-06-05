package cn.geekcity.xiot.spec.codec.generic.notice.device;

import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.notice.device.impl.DevicePropertyChanged;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class DevicePropertyChangedCodec {

    private DevicePropertyChangedCodec() {
    }

    public static JSONObject encode(DevicePropertyChanged x) {
        return new JSONObject()
                .put(Spec.PROPERTY, PropertyOperationCodec.Notify.QUERY.encode(x.property()))
                .put("timestamp", x.timestamp());
    }

    public static DevicePropertyChanged decode(JSONObject object) {
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new DevicePropertyChanged(timestamp, PropertyOperationCodec.Notify.QUERY.decode(object.optJSONObject(Spec.PROPERTY)));
    }
}