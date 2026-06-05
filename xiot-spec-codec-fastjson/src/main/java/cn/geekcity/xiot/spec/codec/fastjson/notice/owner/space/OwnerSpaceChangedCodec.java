package cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space;

import cn.geekcity.xiot.spec.codec.fastjson.space.basic.SpaceBasicCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.space.OwnerSpaceChanged;
import com.alibaba.fastjson.JSONObject;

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

        JSONObject space = SpaceBasicCodec.encode(x.space());
        o.put("space", space);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpaceChanged decode(JSONObject o) {
        String appId = o.getString("appId");
        String ownerId = o.getString("ownerId");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        JSONObject space = o.getJSONObject("space");
        String reason = o.getString("reason");
        Long timestamp = o.getLong("timestamp");
        return new OwnerSpaceChanged(timestamp, appId, ownerId, userId, SpaceBasicCodec.decode(space));
    }
}
