package cn.geekcity.xiot.spec.codec.vertx.notice.owner.home;

import cn.geekcity.xiot.spec.notice.owner.impl.home.OwnerHomeRemoved;
import io.vertx.core.json.JsonObject;

public final class OwnerHomeRemovedCodec {

    private OwnerHomeRemovedCodec() {
    }

    public static JsonObject encode(OwnerHomeRemoved x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("homeId", x.homeId());
        o.put("timestamp", x.timestamp());

        if (x.isError()) {
            o.put("status", x.status());
            o.put("description", x.description());
        }

        return o;
    }

    public static OwnerHomeRemoved decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        String homeId = object.getString("homeId");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());

        OwnerHomeRemoved x = new OwnerHomeRemoved(timestamp, appId, ownerId, userId, homeId);
        x.status(object.getInteger("status", 0));
        x.description(object.getString("description", null));
        return x;
    }
}
