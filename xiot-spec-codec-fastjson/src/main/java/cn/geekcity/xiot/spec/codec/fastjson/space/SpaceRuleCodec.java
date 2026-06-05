package cn.geekcity.xiot.spec.codec.fastjson.space;

import cn.geekcity.xiot.spec.codec.fastjson.space.element.rule.RuleInSpaceCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.space.SpaceRule;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SpaceRuleCodec {

    public static SpaceRule decode(JSONObject o) {
        String spaceId = FastJsonUtil.getStringWithDefault(o,"spaceId", "");
        String spaceRootId = FastJsonUtil.getStringWithDefault(o,"spaceRootId", "");
        String id = FastJsonUtil.getStringWithDefault(o,"id", "");
        int index = FastJsonUtil.getIntWithDefault(o, "index", 0);
        return new SpaceRule(spaceId, spaceRootId, id, index);
    }

    public static JSONObject encode(SpaceRule x) {
        return RuleInSpaceCodec.encode(x)
                .fluentPut("spaceId", x.spaceId())
                .fluentPut("spaceRootId", x.spaceRootId());
    }

    public static JSONArray encode(List<SpaceRule> rules) {
        JSONArray array = new JSONArray();

        if (rules != null) {
            for (SpaceRule x : rules) {
                array.add(encode(x));
            }
        }

        return array;
    }

    public static List<SpaceRule> decode(JSONArray array) {
        List<SpaceRule> users = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                users.add(decode(array.getJSONObject(i)));
            }
        }

        return users;
    }
}
