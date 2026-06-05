package cn.geekcity.xiot.spec.codec.fastjson.notice.owner;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.rule.RuleCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleChanged;

/**
 * @author ouyang
 */
public final class OwnerRuleChangedCodec {

    private OwnerRuleChangedCodec() {
    }

    public static JSONObject encode(OwnerRuleChanged x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JSONObject rule = RuleCodec.encode(x.rule());
        o.put("rule", rule);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerRuleChanged decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        JSONObject rule = o.getJSONObject("rule");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new OwnerRuleChanged(timestamp, appId, ownerId, userId, RuleCodec.decode(rule));
    }
}
