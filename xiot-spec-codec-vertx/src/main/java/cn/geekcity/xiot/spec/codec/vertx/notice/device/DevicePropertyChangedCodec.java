package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.constant.Spec;
import cn.geekcity.xiot.spec.notice.device.impl.DevicePropertyChanged;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class DevicePropertyChangedCodec {

    private DevicePropertyChangedCodec() {
    }

    public static JsonObject encode(DevicePropertyChanged x) {
        return new JsonObject().put(Spec.PROPERTY, PropertyOperationCodec.Notify.QUERY.encode(x.property()))
                .put("timestamp", x.timestamp());
    }

    public static DevicePropertyChanged decode(JsonObject object) {
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DevicePropertyChanged(timestamp, PropertyOperationCodec.Notify.QUERY.decode(object.getJsonObject(Spec.PROPERTY, null)));
    }
}