package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.operation.RuleOperation;
import cn.geekcity.xiot.spec.status.Status;

/**
 * Author zhanghaitao039
 * create 2022/3/8 3:10 下午
 */
public class RuleOperationCodec {

    private RuleOperationCodec() {
    }

    public static final Query QUERY = new Query();
    public static final Result RESULT = new Result();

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

    public static class Result extends AbstractOperationCodec<RuleOperation, JSONObject> {

        @Override
        public RuleOperation decode(Object o) {
            if (!(o instanceof JSONObject)) {
                return null;
            }

            JSONObject object = (JSONObject) o;

            int status = FastJsonUtil.getIntWithDefault(object, "status", Status.COMPLETED);
            String description = FastJsonUtil.getStringWithDefault(object, "description", "");

            String ruleId = FastJsonUtil.getStringWithDefault(object, "ruleId", "");

            RuleOperation operation = new RuleOperation(ruleId);
            operation.status(status);

            if (operation.isError()) {
                operation.description(description);
            }

            return operation;
        }

        @Override
        public JSONObject encode(RuleOperation operation) {
            JSONObject object = new JSONObject();
            object.put("ruleId", operation.ruleId());
            object.put("status", operation.status());
            if (!operation.isCompleted()) {
                object.put("description", operation.description());
            }

            return object;
        }
    }
}
