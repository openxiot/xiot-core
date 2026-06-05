package cn.geekcity.xiot.spec.codec.fastjson.rule.parser.json.operation;

import cn.geekcity.xiot.spec.codec.fastjson.operation.ArgumentOperationCodec;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.xid.ActionID;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

public class ActionOperationJsonParser {

    public static ActionOperation decode(JSONObject o) {
        ActionID aid = ActionID.parse(FastJsonUtil.getStringWithDefault(o, "aid", ""));

        ActionOperation operation = new ActionOperation(aid);

        Object in = FastJsonUtil.getObjectWithDefault(o, "value", null);
        if (in != null) {
            if (in instanceof JSONArray) {
                operation.in(ArgumentOperationCodec.decode((JSONArray) in));
            } else if (in instanceof JSONObject) {
                operation.argumentsCompact(true);
                operation.in(ArgumentOperationCodec.decode((JSONObject) in));
            }
        }

        return operation;
    }
}
