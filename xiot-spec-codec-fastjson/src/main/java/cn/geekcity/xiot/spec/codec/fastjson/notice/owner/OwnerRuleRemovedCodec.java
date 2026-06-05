package cn.geekcity.xiot.spec.codec.fastjson.notice.owner;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleRemoved;

/**
 * Author zhanghaitao039
 * create 2021/9/8 5:11 下午
 */
public class OwnerRuleRemovedCodec {

    private OwnerRuleRemovedCodec() {
    }

    public static JSONObject encode(OwnerRuleRemoved x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("ruleId", x.ruleId());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerRuleRemoved decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        String ruleId = o.getString("ruleId");
        String reason = FastJsonUtil.getStringWithDefault(o, "reason", "");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new OwnerRuleRemoved(timestamp, appId, ownerId, userId, ruleId);
    }
}
