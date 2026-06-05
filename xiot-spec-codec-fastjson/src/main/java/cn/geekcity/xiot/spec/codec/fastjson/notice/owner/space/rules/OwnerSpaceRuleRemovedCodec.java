package cn.geekcity.xiot.spec.codec.fastjson.notice.owner.space.rules;

import cn.geekcity.xiot.spec.codec.fastjson.space.SpaceRuleCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.space.rules.OwnerSpaceRuleRemoved;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * @author ouyang
 */
public final class OwnerSpaceRuleRemovedCodec {

    private OwnerSpaceRuleRemovedCodec() {
    }

    public static JSONObject encode(OwnerSpaceRuleRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        if (x.userId() != null) {
            o.put("userId", x.userId());
        }

        o.put("rules", SpaceRuleCodec.encode(x.rules()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerSpaceRuleRemoved decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        JSONArray rules = FastJsonUtil.getArrayWithDefault(o, "rules", new JSONArray());
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());

        OwnerSpaceRuleRemoved x = new OwnerSpaceRuleRemoved(timestamp, appId, ownerId, userId, SpaceRuleCodec.decode(rules));
        x.status(FastJsonUtil.getIntWithDefault(o, "status", 0));
        x.description(FastJsonUtil.getStringWithDefault(o, "description", null));
        return x;
    }
}
