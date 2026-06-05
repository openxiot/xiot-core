package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerPropertiesChanged;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerPropertiesChangedCodec {

    private OwnerPropertiesChangedCodec() {
    }

    public static JsonObject encode(OwnerPropertiesChanged x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("properties", PropertyOperationCodec.Notify.QUERY.encode(x.properties()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerPropertiesChanged decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        JsonArray properties = object.getJsonArray("properties");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerPropertiesChanged(timestamp, appId, ownerId, userId, PropertyOperationCodec.Notify.QUERY.decode(properties));
    }
}
