package cn.geekcity.xiot.spec.codec.vertx.operation;

import cn.geekcity.xiot.spec.operation.RuleOperation;
import cn.geekcity.xiot.spec.status.Status;
import io.vertx.core.json.JsonObject;

/**
 * Author zhanghaitao039
 * create 2022/3/8 3:10 下午
 */
public class RuleOperationCodec {

    private RuleOperationCodec() {
    }

    public static final RuleOperationCodec.Query QUERY = new RuleOperationCodec.Query();
    public static final RuleOperationCodec.Result RESULT = new RuleOperationCodec.Result();

    public static class Query extends AbstractOperationCodec<RuleOperation, String> {

        @Override
        public RuleOperation decode(Object o) {
            if (!(o instanceof String)) {
                return null;
            }

            return new RuleOperation((String) o);
        }

        @Override
        public String encode(RuleOperation operation) {
            if (operation.isError()) {
                return null;
            }
            return operation.ruleId();
        }
    }

    public static class Result extends AbstractOperationCodec<RuleOperation, JsonObject> {

        @Override
        public RuleOperation decode(Object o) {
            if (!(o instanceof JsonObject)) {
                return null;
            }

            JsonObject object = (JsonObject) o;

            int status = object.getInteger("status", Status.COMPLETED);
            String description = object.getString("description", "");

            String ruleId = object.getString("ruleId", "");

            RuleOperation operation = new RuleOperation(ruleId);
            operation.status(status);

            if (operation.isError()) {
                operation.description(description);
            }

            return operation;
        }

        @Override
        public JsonObject encode(RuleOperation operation) {
            JsonObject object = new JsonObject();
            object.put("ruleId", operation.ruleId());
            object.put("status", operation.status());
            if (!operation.isCompleted()) {
                object.put("description", operation.description());
            }

            return object;
        }
    }
}
