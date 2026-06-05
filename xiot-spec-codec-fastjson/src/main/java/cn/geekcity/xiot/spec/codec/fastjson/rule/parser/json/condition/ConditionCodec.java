package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition;

import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.ComplexConditionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.EventConditionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.ExternalConditionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.condition.impl.PropertyConditionCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.rule.condition.*;
import com.alibaba.fastjson.JSONObject;

public class ConditionCodec {

    public static JSONObject encode(AbstractCondition condition) {
        if (condition instanceof ComplexCondition) {
            ComplexCondition c = (ComplexCondition) condition;
            return new JSONObject()
                    .fluentPut("conditions", ComplexConditionCodec.encode(c))
                    .fluentPut("operator", c.operator().toString());
        }

        if (condition instanceof PropertyCondition) {
            PropertyCondition c = (PropertyCondition) condition;
            return new JSONObject()
                    .fluentPut("condition", PropertyConditionCodec.encode(c));
        }

        if (condition instanceof EventCondition) {
            EventCondition c = (EventCondition) condition;
            return new JSONObject()
                    .fluentPut("condition", EventConditionCodec.encode(c));
        }

        if (condition instanceof ExternalCondition) {
            ExternalCondition c = (ExternalCondition) condition;
            return new JSONObject()
                    .fluentPut("condition", ExternalConditionCodec.encode(c));
        }

        throw new IllegalArgumentException("condition not supported: " + condition.getClass().getSimpleName());
    }

    public static JSONObject encodeSimpleCondition(AbstractCondition condition) {
        if (condition instanceof PropertyCondition) {
            PropertyCondition c = (PropertyCondition) condition;
            return PropertyConditionCodec.encode(c);
        }

        if (condition instanceof EventCondition) {
            EventCondition c = (EventCondition) condition;
            return EventConditionCodec.encode(c);
        }

        if (condition instanceof ExternalCondition) {
            ExternalCondition c = (ExternalCondition) condition;
            return ExternalConditionCodec.encode(c);
        }

        throw new IllegalArgumentException("condition not supported: " + condition.getClass().getSimpleName());
    }

    public static AbstractCondition decode(JSONObject o) {
        if (o == null) {
            return null;
        }

        if (o.containsKey("conditions")) {
            return ComplexConditionCodec.decode(o);
        }

        JSONObject condition = FastJsonUtil.getJsonWithDefault(o, "condition", o);
        String type = condition.getString("type");
        switch (type) {
            case "property-changed":
                return PropertyConditionCodec.decode(condition);

            case "event-occurred":
                return EventConditionCodec.decode(condition);

            case "external":
                return ExternalConditionCodec.decode(condition);

            default:
                throw new IllegalArgumentException("condition not supported: " + condition);
        }
    }
}
