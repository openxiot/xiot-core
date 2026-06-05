package cn.geekcity.xiot.spec.codec.generic.notice.owner.space;

import cn.geekcity.xiot.spec.codec.generic.space.SpaceCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpaceAdded;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerSpaceAddedCodec {

    private OwnerSpaceAddedCodec() {
    }

    public static JSONObject encode(OwnerSpaceAdded x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JSONObject space = SpaceCodec.encode(x.space());
        o.put("space", space);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpaceAdded decode(JSONObject object) {
        String appId = object.getString("appId");
        String ownerId = object.getString("ownerId");
        String userId = object.optString("userId", null);

        JSONObject space = object.getJSONObject("space");
        Long timestamp = object.getLong("timestamp");
        return new OwnerSpaceAdded(timestamp, appId, ownerId, userId, SpaceCodec.decode(space));
    }
}
