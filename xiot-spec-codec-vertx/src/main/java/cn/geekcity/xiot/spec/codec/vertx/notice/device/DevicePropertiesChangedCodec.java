package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DevicePropertiesChanged;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.List;

/**
 * @author ouyang
 */
public final class DevicePropertiesChangedCodec {

    private DevicePropertiesChangedCodec() {
    }

    public static JsonObject encode(DevicePropertiesChanged x) {
        JsonObject o = new JsonObject();
        o.put("properties", PropertyOperationCodec.Notify.QUERY.encode(x.properties()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DevicePropertiesChanged decode(JsonObject object) {
        JsonArray array = object.getJsonArray("properties", new JsonArray());
        List<PropertyOperation> properties = PropertyOperationCodec.Notify.QUERY.decode(array);
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DevicePropertiesChanged(timestamp, properties);
    }
}