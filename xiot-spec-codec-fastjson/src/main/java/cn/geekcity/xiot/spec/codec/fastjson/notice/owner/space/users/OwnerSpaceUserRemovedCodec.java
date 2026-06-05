package cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.users;

import cn.geekcity.xiot.spec.codec.fastjson.space.SpaceUserCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.space.users.OwnerSpaceUserRemoved;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerSpaceUserRemovedCodec {

    private OwnerSpaceUserRemovedCodec() {
    }

    public static JSONObject encode(OwnerSpaceUserRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        if (x.userId() != null) {
            o.put("userId", x.userId());
        }

        o.put("users", SpaceUserCodec.encode(x.users()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpaceUserRemoved decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        JSONArray users = FastJsonUtil.getArrayWithDefault(o, "users", new JSONArray());
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());

        OwnerSpaceUserRemoved x = new OwnerSpaceUserRemoved(timestamp, appId, ownerId, userId, SpaceUserCodec.decode(users));
        x.status(FastJsonUtil.getIntWithDefault(o, "status", 0));
        x.description(FastJsonUtil.getStringWithDefault(o, "description", null));
        return x;
    }
}
