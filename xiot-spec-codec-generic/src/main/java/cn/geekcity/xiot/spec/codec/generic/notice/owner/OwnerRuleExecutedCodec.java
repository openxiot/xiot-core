package cn.geekcity.xiot.spec.codec.generic.notice.owner;

import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleExecuted;
import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.spec.rule.parser.rdl.operation.OperationParser;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class OwnerRuleExecutedCodec {

    private OwnerRuleExecutedCodec() {
    }

    public static JSONObject encode(OwnerRuleExecuted x) {
        JSONObject o = new JSONObject();
        o.put("appId", x.appId());
        o.put("ownerId", x.ownerId());
        o.put("userId", x.userId());

        o.put("ruleId", x.ruleId());
        o.put("status", x.status());
        o.put("description", x.description());
        JSONArray jsonArray = new JSONArray();
        for (AbstractOperation operation : x.operations()) {
            JSONObject tmp = new JSONObject();
            tmp.put("operation", operation.toString());
            tmp.put("status", operation.status());
            if (operation.status() != 0) {
                tmp.put("description", operation.description());
            }
            jsonArray.put(tmp);
        }
        o.put("operations", jsonArray);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerRuleExecuted decode(JSONObject object) {
        String appId = object.optString("appId", "");
        String ownerId = object.optString("ownerId", "");
        String userId = object.optString("userId", null);

        String ruleId = object.getString("ruleId");
        int status = object.optInt("status", 0);
        String description = object.optString("description", "");
        JSONArray jsonArray = object.getJSONArray("operations");
        List<AbstractOperation> operations = new ArrayList<>();
        for (Object item : jsonArray) {
            if (item instanceof JSONObject) {
                JSONObject tmp = (JSONObject) item;
                List<AbstractOperation> operationsTmp = new OperationParser().parse(tmp.getString("operation"));
                if (operationsTmp.size() == 1) {
                    AbstractOperation operation = operationsTmp.get(0);
                    operation.status(tmp.optInt("status", 0));
                    operation.description(tmp.optString("description", ""));
                    operations.add(operation);
                }
            }
        }
        Long timestamp = object.optLong("timestamp", System.currentTimeMillis());
        return new OwnerRuleExecuted(timestamp, appId, ownerId, userId, ruleId, status, description, operations);
    }
}
