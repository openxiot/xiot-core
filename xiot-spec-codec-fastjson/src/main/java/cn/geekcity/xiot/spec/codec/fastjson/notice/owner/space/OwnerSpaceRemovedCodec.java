package cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpaceRemoved;
import com.alibaba.fastjson.JSONObject;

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

    public static OwnerSpaceRemoved decode(JSONObject o) {
        String appId = o.getString("appId");
        String ownerId = o.getString("ownerId");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        String spaceId = o.getString("spaceId");
        String reason = o.getString("reason");
        Long timestamp = o.getLong("timestamp");
        return new OwnerSpaceRemoved(timestamp, appId, ownerId, userId, spaceId);
    }
}
