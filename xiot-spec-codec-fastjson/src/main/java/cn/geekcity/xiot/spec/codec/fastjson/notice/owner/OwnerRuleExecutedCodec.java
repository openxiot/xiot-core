package cn.geekcity.xiot.spec.codec.fastjson.notice.owner;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.owner.impl.OwnerRuleExecuted;
import cn.geekcity.xiot.spec.operation.AbstractOperation;
import cn.geekcity.xiot.spec.rule.parser.rdl.operation.OperationParser;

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
            jsonArray.add(tmp);
        }
        o.put("operations", jsonArray);
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static OwnerRuleExecuted decode(JSONObject o) {
        String appId = FastJsonUtil.getStringWithDefault(o, "appId", "");
        String ownerId = FastJsonUtil.getStringWithDefault(o, "ownerId", "");
        String userId = FastJsonUtil.getStringWithDefault(o, "userId", null);

        String ruleId = o.getString("ruleId");
        int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
        String description = FastJsonUtil.getStringWithDefault(o,"description", "");
        JSONArray jsonArray = o.getJSONArray("operations");
        List<AbstractOperation> operations = new ArrayList<>();
        for (Object item : jsonArray) {
            if (item instanceof JSONObject) {
                JSONObject tmp = (JSONObject) item;
                List<AbstractOperation> operationsTmp = new OperationParser().parse(tmp.getString("operation"));
                if (operationsTmp.size() == 1) {
                    AbstractOperation operation = operationsTmp.get(0);
                    operation.status(tmp.getIntValue("status"));
                    operation.description(tmp.getString("description"));
                    operations.add(operation);
                }
            }
        }
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new OwnerRuleExecuted(timestamp, appId, ownerId, userId, ruleId, status, description, operations);
    }
}
