package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json;

import cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.ConditionCodec;
import cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.operation.OperationJsonParser;
import cn.geekcity.xiot.spec.rule.RuleContent;
import io.vertx.core.json.JsonObject;

public class RuleContentJsonParser {

    public RuleContent decode(JsonObject o) {
        return new RuleContent(
                ConditionCodec.decode(o.getJsonObject("trigger", null)),
                ConditionCodec.decode(o.getJsonObject("constraint", null)),
                OperationJsonParser.decode(o.getJsonArray("operations"))
        );
    }

    public JsonObject encode(RuleContent content) {
        JsonObject o = new JsonObject();

        if (content.trigger() != null) {
            o.put("trigger", ConditionCodec.encode(content.trigger()));
        }

        if (content.constraint() != null) {
            o.put("constraint", ConditionCodec.encode(content.constraint()));
        }

        if (content.operations() != null) {
            o.put("operations", OperationJsonParser.encode(content.operations()));
        }

        return o;
    }
}
