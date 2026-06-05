package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json;

import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.ConditionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.operation.OperationJsonParser;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.rule.RuleContent;
import com.alibaba.fastjson.JSONObject;

public class RuleContentJsonParser {

    public RuleContent decode(JSONObject o) {
        return new RuleContent(
                ConditionCodec.decode(FastJsonUtil.getJsonWithDefault(o, "trigger", null)),
                ConditionCodec.decode(FastJsonUtil.getJsonWithDefault(o, "constraint", null)),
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
