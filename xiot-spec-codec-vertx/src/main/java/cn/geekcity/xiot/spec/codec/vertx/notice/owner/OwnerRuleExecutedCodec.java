package cn.geekcity.xiot.spec.codec.vertx.notice.owner;

import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleExecuted;
import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.spec.rule.parser.rdl.operation.OperationParser;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class OwnerRuleExecutedCodec {

    private OwnerRuleExecutedCodec() {
    }

    public static JsonObject encode(OwnerRuleExecuted x) {
        JsonObject o = new JsonObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("ruleId", x.ruleId());
        o.put("status", x.status());
        o.put("description", x.description());
        JsonArray jsonArray = new JsonArray();
        for (AbstractOperation operation : x.operations()) {
            JsonObject tmp = new JsonObject();
            tmp.put("operation", operation.toString());
            tmp.put("status", operation.status());
            if (operation.status() != 0) {
                tmp.put("description", operation.description());
            }
            jsonArray.add(tmp);
        }
        o.put("operations", jsonArray);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerRuleExecuted decode(JsonObject object) {
        String appId = object.getString("appId", "");
        String ownerId = object.getString("ownerId", "");
        String userId = object.getString("userId", null);

        String ruleId = object.getString("ruleId");
        int status = object.getInteger("status", 0);
        String description = object.getString("description", "");
        JsonArray jsonArray = object.getJsonArray("operations");
        List<AbstractOperation> operations = new ArrayList<>();
        for (Object item : jsonArray) {
            if (item instanceof JsonObject) {
                JsonObject tmp = (JsonObject) item;
                List<AbstractOperation> operationsTmp = new OperationParser().parse(tmp.getString("operation"));
                if (operationsTmp.size() == 1) {
                    AbstractOperation operation = operationsTmp.get(0);
                    operation.status(tmp.getInteger("status"));
                    operation.description(tmp.getString("description"));
                    operations.add(operation);
                }
            }
        }
        Long timestamp = object.getLong("timestamp", System.currentTimeMillis());
        return new OwnerRuleExecuted(timestamp, appId, ownerId, userId, ruleId, status, description, operations);
    }
}
