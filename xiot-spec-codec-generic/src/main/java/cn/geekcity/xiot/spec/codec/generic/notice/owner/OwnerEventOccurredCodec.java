package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.codec.generic.operation.EventOperationCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerEventOccurred;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerEventOccurredCodec {

    private OwnerEventOccurredCodec() {
    }

    public static JSONObject encode(OwnerEventOccurred x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("event", EventOperationCodec.QUERY.encode(x.event()));
        o.put("timestamp", x.timestamp());
		return o;
    }

    public static OwnerEventOccurred decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        JSONObject event = object.optJSONObject("event");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnerEventOccurred(timestamp, appId, ownerId, userId, EventOperationCodec.QUERY.decode(event));
    }
}
