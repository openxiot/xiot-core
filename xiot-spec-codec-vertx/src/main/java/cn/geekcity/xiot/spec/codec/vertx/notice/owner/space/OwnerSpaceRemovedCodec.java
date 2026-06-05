package cn.geekcity.xiot.spec.codec.vertx.notice.owner.space;

import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpaceRemoved;
import io.vertx.core.json.JsonObject;

public final class OwnerSpaceRemovedCodec {

    private OwnerSpaceRemovedCodec() {
    }

    public static JsonObject encode(OwnerSpaceRemoved x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("spaceId", x.spaceId());
        o.put("timestamp", x.timestamp());

        if (x.isError()) {
            o.put("status", x.status());
            o.put("description", x.description());
        }

        return o;
    }

    public static OwnerSpaceRemoved decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        String spaceId = object.getString("spaceId");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());

        OwnerSpaceRemoved x = new OwnerSpaceRemoved(timestamp, appId, ownerId, userId, spaceId);
        x.status(object.getInteger("status", 0));
        x.description(object.getString("description", null));
        return x;
    }
}
