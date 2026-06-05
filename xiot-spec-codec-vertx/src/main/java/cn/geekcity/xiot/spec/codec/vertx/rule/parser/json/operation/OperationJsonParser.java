package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.operation;

import cn.geekcity.xiot.spec.codec.vertx.operation.ArgumentOperationCodec;
import cn.geekcity.xiot.spec.operation.*;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.stream.Collectors;

public class OperationJsonParser {

    public static JsonArray encode(List<AbstractOperation> operations) {
        return new JsonArray(operations.stream().map(OperationJsonParser::encode).collect(Collectors.toList()));
    }

    private static JsonObject encode(AbstractOperation operation) {
        if (operation instanceof PropertyOperation) {
            return new JsonObject()
                    .put("type", "set-property")
                    .put("pid", ((PropertyOperation) operation).pid().toString())
                    .put("value", ((PropertyOperation) operation).value());
        }

        if (operation instanceof ActionOperation) {
            return new JsonObject()
                    .put("type", "invoke-action")
                    .put("aid", ((ActionOperation) operation).aid().toString())
                    .put("value", ArgumentOperationCodec.encode(true, ((ActionOperation) operation).in().values()));
        }

        if (operation instanceof RuleOperation) {
            return new JsonObject()
                    .put("type", "execute")
                    .put("id", ((RuleOperation) operation).ruleId());
        }

        if (operation instanceof SleepOperation) {
            return new JsonObject()
                    .put("type", "sleep")
                    .put("seconds", ((SleepOperation) operation).seconds());
        }

        return null;
    }

    public static List<AbstractOperation> decode(JsonArray o) {
        return o.stream().filter(x -> x instanceof JsonObject).map(x -> decode((JsonObject) x)).collect(Collectors.toList());
    }

    private static AbstractOperation decode(JsonObject o) {
        String type = o.getString("type");
        switch (type) {
            case "set-property":
                return new PropertyOperation(o.getString("pid"), o.getValue("value"));

            case "invoke-action":
                return ActionOperationJsonParser.decode(o);

            case "execute":
                return new RuleOperation(o.getString("id"));

            case "sleep":
                return new SleepOperation(o.getInteger("seconds", 0));

            default:
                throw new IllegalArgumentException("not support operation: " + type);
        }
    }
}
