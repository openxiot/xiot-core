package cn.geekcity.xiot.spec.codec.vertx.notice.owner.space;

import cn.geekcity.xiot.spec.codec.vertx.space.SpaceCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpaceAdded;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerSpaceAddedCodec {

    private OwnerSpaceAddedCodec() {
    }

    public static JsonObject encode(OwnerSpaceAdded x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JsonObject space = SpaceCodec.encode(x.space());
        o.put("space", space);
        o.put("timestamp", x.timestamp());

        if (x.isError()) {
            o.put("status", x.status());
            o.put("description", x.description());
        }

        return o;
    }

    public static OwnerSpaceAdded decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        JsonObject space = object.getJsonObject("space");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());

        OwnerSpaceAdded x = new OwnerSpaceAdded(timestamp, appId, ownerId, userId, SpaceCodec.decode(space));
        x.status(object.getInteger("status", 0));
        x.description(object.getString("description", null));
        return x;
    }
}
