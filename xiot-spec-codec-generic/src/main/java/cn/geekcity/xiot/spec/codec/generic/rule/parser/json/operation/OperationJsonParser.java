package cn.geekcity.xiot.spec.codec.generic.rule.parser.json.operation;

import cn.geekcity.xiot.spec.codec.generic.operation.ArgumentOperationCodec;
import cn.geekcity.xiot.spec.operation.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class OperationJsonParser {

    public static JSONArray encode(List<AbstractOperation> operations) {
        JSONArray array = new JSONArray();

        for (AbstractOperation operation : operations) {
            array.put(OperationJsonParser.encode(operation));
        }

        return array;
    }

    private static JSONObject encode(AbstractOperation operation) {
        if (operation instanceof PropertyOperation) {
            return new JSONObject()
                    .put("type", "set-property")
                    .put("pid", ((PropertyOperation) operation).pid().toString())
                    .put("value", ((PropertyOperation) operation).value());
        }

        if (operation instanceof ActionOperation) {
            return new JSONObject()
                    .put("type", "invoke-action")
                    .put("aid", ((ActionOperation) operation).aid().toString())
                    .put("value", ArgumentOperationCodec.encode(true, ((ActionOperation) operation).in().values()));
        }

        if (operation instanceof RuleOperation) {
            return new JSONObject()
                    .put("type", "execute")
                    .put("id", ((RuleOperation) operation).ruleId());
        }

        if (operation instanceof SleepOperation) {
            return new JSONObject()
                    .put("type", "sleep")
                    .put("seconds", ((SleepOperation) operation).seconds());
        }

        return null;
    }

    public static List<AbstractOperation> decode(JSONArray o) {
        List<AbstractOperation> list = new ArrayList<>();

        for (Object x : o) {
            if (x instanceof JSONObject) {
                list.add(decode((JSONObject)x));
            }
        }

        return list;
    }

    private static AbstractOperation decode(JSONObject o) {
        String type = o.getString("type");
        switch (type) {
            case "set-property":
                return new PropertyOperation(o.getString("pid"), o.get("value"));

            case "invoke-action":
                return ActionOperationJsonParser.decode(o);

            case "execute":
                return new RuleOperation(o.getString("id"));

            case "sleep":
                return new SleepOperation(o.getInt("seconds"));

            default:
                throw new IllegalArgumentException("not support operation: " + type);
        }
    }
}
