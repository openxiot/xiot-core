package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.codec.vertx.device.DeviceCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceChildrenAdded;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class DeviceChildrenAddedCodec {

    private DeviceChildrenAddedCodec() {
    }

    public static JsonObject encode(DeviceChildrenAdded x) {
        JsonObject o = new JsonObject();
        o.put("did", x.did());
        o.put("children", DeviceCodec.encode(x.children()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceChildrenAdded decode(JsonObject object) {
        String did = object.getString("did", "");
        JsonArray array = object.getJsonArray("children", new JsonArray());
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DeviceChildrenAdded(timestamp, did).children(DeviceCodec.decode(array));
    }
}
