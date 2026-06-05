package cn.geekcity.xiot.spec.codec.fastjson.notice.owner;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.rule.RuleCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleAdded;

/**
 * Author zhanghaitao039
 * create 2021/9/8 5:10 下午
 */
public class OwnerRuleAddedCodec {

    private OwnerRuleAddedCodec() {
    }

    public static JSONObject encode(OwnerRuleAdded x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        JSONObject rule = RuleCodec.encode(x.rule());
        o.put("rule", rule);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerRuleAdded decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        JSONObject rule = o.getJSONObject("rule");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new OwnerRuleAdded(timestamp, appId, ownerId, userId, RuleCodec.decode(rule));
    }
}
