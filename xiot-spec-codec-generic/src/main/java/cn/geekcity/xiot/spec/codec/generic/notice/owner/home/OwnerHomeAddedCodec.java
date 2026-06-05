package cn.geekcity.xiot.spec.codec.generic.notice.owner.home;

import cn.geekcity.xiot.spec.codec.generic.space.SpaceCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.home.OwnerHomeAdded;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerHomeAddedCodec {

    private OwnerHomeAddedCodec() {
    }

    public static JSONObject encode(OwnerHomeAdded x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JSONObject home = SpaceCodec.encode(x.home());
        o.put("home", home);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerHomeAdded decode(JSONObject object) {
        String appId = object.getString("appId");
        String ownerId = object.getString("ownerId");
        String userId = object.optString("userId", null);

        JSONObject home = object.getJSONObject("home");
        Long timestamp = object.getLong("timestamp");
        return new OwnerHomeAdded(timestamp, appId, ownerId, userId, SpaceCodec.decode(home));
    }
}
