package cn.geekcity.xiot.spec.codec.generic.rule;

import cn.geekcity.xiot.spec.codec.generic.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.generic.rule.parser.RuleContentHelper;
import cn.geekcity.xiot.spec.rule.Rule;
import cn.geekcity.xiot.spec.rule.RuleContent;
import cn.geekcity.xiot.spec.rule.RuleFormat;
import cn.geekcity.xiot.spec.rule.RuleType;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class RuleCodec {

    private RuleCodec() {
    }

    public static Rule decode(JSONObject o) {
        String id = o.optString("id", "");
        String name = o.optString("name", "");
        Map<String, String> description = DescriptionCodec.decode(o.get("description"));
        RuleFormat format = RuleFormat.of(o.getString("format"));
        RuleContent content = RuleContentHelper.decode(format, o.get("content"));
        String actuator = o.optString("actuator", null);
        boolean enabled = o.optBoolean("enabled", true);
        long createAt = o.optLong("createAt", 0L);
        long updateAt = o.optLong("updateAt", 0L);
        String appId = o.optString("appId", null);
        String ownerId = o.optString("ownerId", null);

        return new Rule()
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

        object.put("name", rule.name())
                .put("description", DescriptionCodec.encode(rule.description()))
                .put("format", rule.format().toString())
                .put("content", RuleContentHelper.encode(rule.format(), rule.content()));

        if (rule.type() != RuleType.MANUAL) {
            object.put("enabled", rule.enabled());
        }

        if (rule.actuator() != null) {
            object.put("actuator", rule.actuator());
        }

        if (rule.createAt() != null) {
            object.put("createAt", rule.createAtTime());
        }

        if (rule.updateAt() != null) {
            object.put("updateAt", rule.updateAtTime());
        }

        if (rule.appId() != null) {
            object.put("appId", rule.appId());
        }

        if (rule.ownerId() != null) {
            object.put("ownerId", rule.ownerId());
        }

        return object;
    }

    public static JSONArray encode(List<Rule> rules) {
        List<JSONObject> list = new ArrayList<>();

        for (Rule rule : rules) {
            list.add(encode(rule));
        }

        return new JSONArray(list);
    }

    public static List<Rule> decode(JSONArray array) {
        List<Rule> list = new ArrayList<>();

        for (Object o : array) {
            if (o instanceof JSONObject) {
                list.add(decode((JSONObject) o));
            }
        }

        return list;
    }
}
