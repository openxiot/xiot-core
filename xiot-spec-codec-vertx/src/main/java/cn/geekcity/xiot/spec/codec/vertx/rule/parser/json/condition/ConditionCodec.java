package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition;

import cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl.ComplexConditionCodec;
import cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl.EventConditionCodec;
import cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl.ExternalConditionCodec;
import cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.condition.impl.PropertyConditionCodec;
import cn.geekcity.xiot.spec.rule.condition.*;
import io.vertx.core.json.JsonObject;

public class ConditionCodec {

    public static JsonObject encode(AbstractCondition condition) {
        if (condition instanceof ComplexCondition) {
            ComplexCondition c = (ComplexCondition) condition;
            return new JsonObject()
                    .put("conditions", ComplexConditionCodec.encode(c))
                    .put("operator", c.operator().toString());
        }

        if (condition instanceof PropertyCondition) {
            PropertyCondition c = (PropertyCondition) condition;
            return new JsonObject()
                    .put("condition", PropertyConditionCodec.encode(c));
        }

        if (condition instanceof EventCondition) {
            EventCondition c = (EventCondition) condition;
            return new JsonObject()
                    .put("condition", EventConditionCodec.encode(c));
        }

        if (condition instanceof ExternalCondition) {
            ExternalCondition c = (ExternalCondition) condition;
            return new JsonObject()
                    .put("condition", ExternalConditionCodec.encode(c));
        }

        throw new IllegalArgumentException("condition not supported: " + condition.getClass().getSimpleName());
    }

    public static JsonObject encodeSimpleCondition(AbstractCondition condition) {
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

    public static AbstractCondition decode(JsonObject o) {
        if (o == null) {
            return null;
        }

        if (o.containsKey("conditions")) {
            return ComplexConditionCodec.decode(o);
        }

        JsonObject condition = o.getJsonObject("condition", o);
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
