package cn.geekcity.xiot.spec.codec.vertx.rule;

import cn.geekcity.xiot.spec.codec.vertx.definition.DescriptionCodec;
import cn.geekcity.xiot.spec.codec.vertx.rule.parser.RuleContentHelper;
import cn.geekcity.xiot.spec.rule.Rule;
import cn.geekcity.xiot.spec.rule.RuleContent;
import cn.geekcity.xiot.spec.rule.RuleFormat;
import cn.geekcity.xiot.spec.rule.RuleType;
import cn.geekcity.xiot.spec.where.Where;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RuleCodec {

    public static Rule decode(JsonObject o) {
        String id = o.getString("id");
        String name = o.getString("name");
        Map<String, String> description = DescriptionCodec.decode(o.getValue("description"));
        RuleFormat format = RuleFormat.of(o.getString("format"));
        RuleContent content = RuleContentHelper.decode(format, o.getValue("content"));
        String actuator = o.getString("actuator", null);
        boolean enabled = o.getBoolean("enabled", true);
        String appId = o.getString("appId", null);
        String ownerId = o.getString("ownerId", null);
        long createAt = o.getLong("createAt", 0L);
        long updateAt = o.getLong("updateAt", 0L);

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
                .ownerId(ownerId);
    }

    public static JsonObject encode(Rule rule) {
        JsonObject object = new JsonObject();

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

    public static JsonArray encode(List<Rule> rules) {
        JsonArray jsonArray = new JsonArray();

        if (rules != null) {
            for (Rule intent : rules) {
                jsonArray.add(encode(intent));
            }
        }

        return jsonArray;
    }

    public static List<Rule> decode(JsonArray array) {
        List<Rule> rules = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                rules.add(decode(array.getJsonObject(i)));
            }
        }

        return rules;
    }
}
