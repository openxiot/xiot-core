package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.operation;

import cn.geekcity.xiot.spec.codec.fastjson.operation.ArgumentOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.operation.*;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.List;
import java.util.stream.Collectors;

public class OperationJsonParser {

    public static JSONArray encode(List<AbstractOperation> operations) {
        return new JSONArray(operations.stream().map(OperationJsonParser::encode).collect(Collectors.toList()));
    }

    private static JSONObject encode(AbstractOperation operation) {
        if (operation instanceof PropertyOperation) {
            return new JSONObject()
                    .fluentPut("type", "set-property")
                    .fluentPut("pid", ((PropertyOperation) operation).pid().toString())
                    .fluentPut("value", ((PropertyOperation) operation).value());
        }

        if (operation instanceof ActionOperation) {
            return new JSONObject()
                    .fluentPut("type", "invoke-action")
                    .fluentPut("aid", ((ActionOperation) operation).aid().toString())
                    .fluentPut("value", ArgumentOperationCodec.encode(true, ((ActionOperation) operation).in().values()));
        }

        if (operation instanceof RuleOperation) {
            return new JSONObject()
                    .fluentPut("type", "execute")
                    .fluentPut("id", ((RuleOperation) operation).ruleId());
        }

        if (operation instanceof SleepOperation) {
            return new JSONObject()
                    .fluentPut("type", "sleep")
                    .fluentPut("seconds", ((SleepOperation) operation).seconds());
        }

        return null;
    }

    public static List<AbstractOperation> decode(JSONArray o) {
        return o.stream().filter(x -> x instanceof JSONObject).map(x -> decode((JSONObject) x)).collect(Collectors.toList());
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
                return new SleepOperation(FastJsonUtil.getIntWithDefault(o, "seconds", 0));

            default:
                throw new IllegalArgumentException("not support operation: " + type);
        }
    }
}
