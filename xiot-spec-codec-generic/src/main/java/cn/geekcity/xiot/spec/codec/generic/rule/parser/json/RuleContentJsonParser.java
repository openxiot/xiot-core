package cn.geekcity.xiot.spec.codec.generic.rule.parser.json;

import cn.geekcity.xiot.spec.codec.generic.rule.parser.json.condition.ConditionCodec;
import cn.geekcity.xiot.spec.codec.generic.rule.parser.json.operation.OperationJsonParser;
import cn.geekcity.xiot.spec.rule.RuleContent;
import org.json.JSONObject;

public class RuleContentJsonParser {

    public RuleContent decode(JSONObject o) {
        return new RuleContent(
                ConditionCodec.decode(o.optJSONObject("trigger")),
                ConditionCodec.decode(o.optJSONObject("constraint")),
                OperationJsonParser.decode(o.getJSONArray("operations"))
        );
    }

    public JSONObject encode(RuleContent content) {
        JSONObject o = new JSONObject();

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
