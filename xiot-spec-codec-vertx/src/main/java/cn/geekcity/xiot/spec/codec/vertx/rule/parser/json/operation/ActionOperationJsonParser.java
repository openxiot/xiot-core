package cn.geekcity.xiot.spec.codec.vertx.rule.parser.json.operation;

import cn.geekcity.xiot.spec.codec.vertx.operation.ArgumentOperationCodec;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.xid.ActionID;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public class ActionOperationJsonParser {

    public static ActionOperation decode(JsonObject o) {
        ActionID aid = ActionID.parse(o.getString("aid", ""));

        ActionOperation operation = new ActionOperation(aid);

        Object in = o.getValue("value", null);
        if (in != null) {
            if (in instanceof JsonArray) {
                operation.in(ArgumentOperationCodec.decode((JsonArray) in));
            } else if (in instanceof JsonObject) {
                operation.argumentsCompact(true);
                operation.in(ArgumentOperationCodec.decode((JsonObject) in));
            }
        }

        return operation;
    }
}
