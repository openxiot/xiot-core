package cn.geekcity.xiot.spec.codec.generic.notice.owner.home;

import cn.geekcity.xiot.spec.codec.generic.space.SpaceCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.home.OwnerHomeChanged;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerHomeChangedCodec {

    private OwnerHomeChangedCodec() {
    }

    public static JSONObject encode(OwnerHomeChanged x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JSONObject home = SpaceCodec.encode(x.home());
        o.put("home", home);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerHomeChanged decode(JSONObject object) {
        String appId = object.getString("appId");
        String ownerId = object.getString("ownerId");
        String userId = object.optString("userId", null);

        JSONObject home = object.getJSONObject("home");
        Long timestamp = object.getLong("timestamp");
        return new OwnerHomeChanged(timestamp, appId, ownerId, userId, SpaceCodec.decode(home));
    }
}
