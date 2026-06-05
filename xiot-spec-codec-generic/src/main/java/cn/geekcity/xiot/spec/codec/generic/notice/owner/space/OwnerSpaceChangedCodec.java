package cn.geekcity.xiot.spec.codec.generic.notice.owner.space;

import cn.geekcity.xiot.spec.codec.generic.space.SpaceCodec;
import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpaceChanged;
import org.json.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerSpaceChangedCodec {

    private OwnerSpaceChangedCodec() {
    }

    public static JSONObject encode(OwnerSpaceChanged x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JSONObject space = SpaceCodec.encode(x.space());
        o.put("space", space);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpaceChanged decode(JSONObject object) {
        String appId = object.getString("appId");
        String ownerId = object.getString("ownerId");
        String userId = object.optString("userId", null);

        JSONObject space = object.getJSONObject("space");
        Long timestamp = object.getLong("timestamp");
        return new OwnerSpaceChanged(timestamp, appId, ownerId, userId, SpaceCodec.decode(space));
    }
}
