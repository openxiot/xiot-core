package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.codec.vertx.operation.EventOperationCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerEventOccurred;
import io.vertx.core.json.JsonObject;

/**
 * @author ouyang
 */
public final class OwnerEventOccurredCodec {

    private OwnerEventOccurredCodec() {
    }

    public static JsonObject encode(OwnerEventOccurred x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("event", EventOperationCodec.QUERY.encode(x.event()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerEventOccurred decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        JsonObject event = object.getJsonObject("event");
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerEventOccurred(timestamp, appId, ownerId, userId, EventOperationCodec.QUERY.decode(event));
    }
}
