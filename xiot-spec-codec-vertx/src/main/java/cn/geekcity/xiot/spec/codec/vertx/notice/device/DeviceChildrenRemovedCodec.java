package cn.geekcity.xiot.spec.codec.vertx.notice.device;

import cn.geekcity.xiot.spec.notice.device.impl.DeviceChildrenRemoved;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class DeviceChildrenRemovedCodec {

    private DeviceChildrenRemovedCodec() {
    }

    public static JsonObject encode(DeviceChildrenRemoved x) {
        JsonObject o = new JsonObject();
        o.put("did", x.did());
        o.put("children", x.children());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceChildrenRemoved decode(JsonObject object) {
        String did = object.getString("did", "");
        JsonArray array = object.getJsonArray("children", new JsonArray());
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new DeviceChildrenRemoved(timestamp, did)
                .children(array.stream().filter(x -> x instanceof String).map(x -> (String)x).collect(Collectors.toList()));
    }
}
