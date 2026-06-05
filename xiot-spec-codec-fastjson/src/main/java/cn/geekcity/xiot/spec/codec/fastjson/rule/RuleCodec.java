package cn.geekcity.xiot.spec.codec.fastjson.rule;

import cn.geekcity.xiot.spec.codec.fastjson.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.RuleContentHelper;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.rule.Rule;
import cn.geekcity.xiot.spec.rule.RuleContent;
import cn.geekcity.xiot.spec.rule.RuleFormat;
import cn.geekcity.xiot.spec.rule.RuleType;
import cn.geekcity.xiot.spec.where.Where;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class RuleCodec {

    private RuleCodec() {
    }

    public static Rule decode(JSONObject o) {
        String id = FastJsonUtil.getStringWithDefault(o, "id", "");
        String name = FastJsonUtil.getStringWithDefault(o, "name", "");
        Map<String, String> description = DescriptionCodec.decode(o.get("description"));
        RuleFormat format = RuleFormat.of(o.getString("format"));
        RuleContent content = RuleContentHelper.decode(format, o.get("content"));
        String actuator = FastJsonUtil.getStringWithDefault(o, "actuator", null);
        boolean enabled = FastJsonUtil.getBooleanWithDefault(o, "enable", true);
        String createAt = FastJsonUtil.getStringWithDefault(o, "createAt", "");
        String updateAt = FastJsonUtil.getStringWithDefault(o, "updateAt", "");
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", null);
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", null);
        String where = FastJsonUtil.getStringWithDefault(o, "where", null);

        return new Rule(Where.of(where))
                .id(id)
                .name(name)
                .description(description)
                .format(format)
                .content(content)
                .createAt(createAt)
                .updateAt(updateAt)
                .enabled(enabled)
                .actuator(actuator)
                .appId(appId)
                .ownerId(ownerId)
                ;
    }

    public static JSONObject encode(Rule rule) {
        JSONObject object = new JSONObject();

        if (rule.id() != null && !rule.id().isEmpty()) {
            object.put("id", rule.id());
        }

        object.fluentPut("name", rule.name())
                .fluentPut("description", DescriptionCodec.encode(rule.description()))
                .fluentPut("format", rule.format().toString())
                .put("content", RuleContentHelper.encode(rule.format(), rule.content()));

        if (rule.type() != RuleType.MANUAL) {
            object.put("enabled", rule.enabled());
        }

        if (rule.actuator() != null) {
            object.put("actuator", rule.actuator());
        }

        if (rule.createAt() != null) {
            object.put("createAt", rule.createAt());
        }

        if (rule.updateAt() != null) {
            object.put("updateAt", rule.updateAt());
        }

        if (rule.appId() != null) {
            object.put("appId", rule.appId());
        }

        if (rule.ownerId() != null) {
            object.put("ownerId", rule.ownerId());
        }

        if (rule.where() != null) {
            object.put("where", rule.where().toString());
        }

        return object;
    }

    public static JSONArray encode(List<Rule> rules) {
        JSONArray JsonArray = new JSONArray();
        if (rules != null) {
            for (Rule rule : rules) {
                JsonArray.add(encode(rule));
            }
        }
        return JsonArray;
    }

    public static List<Rule> decode(JSONArray array) {
        List<Rule> rules = new ArrayList<>();
        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                rules.add(decode(array.getJSONObject(i)));
            }
        }
        return rules;
    }
}