package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.codec.vertx.operation.EventOperationCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceEventOccurred;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class DeviceEventOccurredCodec {

    private DeviceEventOccurredCodec() {
    }

    public static JsonObject encode(DeviceEventOccurred x) {
        JsonObject o = new JsonObject();
        o.put("event", EventOperationCodec.QUERY.encode(x.event()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceEventOccurred decode(JsonObject object) {
        JsonObject event = object.getJsonObject("event");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DeviceEventOccurred(timestamp, EventOperationCodec.QUERY.decode(event));
    }
}