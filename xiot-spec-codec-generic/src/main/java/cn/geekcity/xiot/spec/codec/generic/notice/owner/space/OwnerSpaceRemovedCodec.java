package cn.geekcity.xiot.spec.codec.generic.notice.owner.space;

import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpaceRemoved;
import org.json.JSONObject;

public final class OwnerSpaceRemovedCodec {

    private OwnerSpaceRemovedCodec() {
    }

    public static JSONObject encode(OwnerSpaceRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("spaceId", x.spaceId());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpaceRemoved decode(JSONObject object) {
        String appId = object.getString("appId");
        String ownerId = object.getString("ownerId");
        String userId = object.optString("userId", null);

        String spaceId = object.getString("spaceId");
        Long timestamp = object.getLong("timestamp");
        return new OwnerSpaceRemoved(timestamp, appId, ownerId, userId, spaceId);
    }
}
