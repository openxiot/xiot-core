package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.notice.owner.impl.OwnerDeviceRemoved;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerDeviceRemovedCodec {

    private OwnerDeviceRemovedCodec() {
    }

    public static JsonObject encode(OwnerDeviceRemoved x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("did", x.did());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerDeviceRemoved decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        String did = object.getString("did", "");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerDeviceRemoved(timestamp, appId, ownerId, userId, did);
    }
}
