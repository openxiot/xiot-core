package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerPropertiesChanged;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerPropertiesChangedCodec {

    private OwnerPropertiesChangedCodec() {
    }

    public static JSONObject encode(OwnerPropertiesChanged x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("properties", PropertyOperationCodec.Notify.QUERY.encode(x.properties()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerPropertiesChanged decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        JSONArray properties = object.optJSONArray("properties");
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
		return new OwnerPropertiesChanged(timestamp, appId, ownerId, userId, PropertyOperationCodec.Notify.QUERY.decode(properties));
    }
}
