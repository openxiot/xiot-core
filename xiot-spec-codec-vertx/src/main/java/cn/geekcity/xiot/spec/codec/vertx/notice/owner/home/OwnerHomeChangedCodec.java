package cn.geekcity.xiot.spec.codec.vertx.notice.owner.home;

import cn.geekcity.xiot.spec.codec.vertx.space.SpaceCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.home.OwnerHomeChanged;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerHomeChangedCodec {

    private OwnerHomeChangedCodec() {
    }

    public static JsonObject encode(OwnerHomeChanged x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JsonObject home = SpaceCodec.encode(x.home());
        o.put("home", home);
        o.put("timestamp", x.timestamp());

        if (x.isError()) {
            o.put("status", x.status());
            o.put("description", x.description());
        }

        return o;
    }

    public static OwnerHomeChanged decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        JsonObject home = object.getJsonObject("home");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());

        OwnerHomeChanged x = new OwnerHomeChanged(timestamp, appId, ownerId, userId, SpaceCodec.decode(home));
        x.status(object.getInteger("status", 0));
        x.description(object.getString("description", null));
        return x;
    }
}
