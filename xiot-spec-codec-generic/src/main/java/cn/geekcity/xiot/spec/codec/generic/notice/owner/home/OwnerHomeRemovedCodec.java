package cn.geekcity.xiot.spec.codec.generic.notice.owner.home;

import cn.geekcity.xiot.spec.notice.owner.impl.home.OwnerHomeRemoved;
import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpaceRemoved;
import org.json.JSONObject;

public final class OwnerHomeRemovedCodec {

    private OwnerHomeRemovedCodec() {
    }

    public static JSONObject encode(OwnerHomeRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("homeId", x.homeId());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpaceRemoved decode(JSONObject object) {
        String appId = object.getString("appId");
        String ownerId = object.getString("ownerId");
        String userId = object.optString("userId", null);

        String homeId = object.getString("homeId");
        Long timestamp = object.getLong("timestamp");
        return new OwnerSpaceRemoved(timestamp, appId, ownerId, userId, homeId);
    }
}
