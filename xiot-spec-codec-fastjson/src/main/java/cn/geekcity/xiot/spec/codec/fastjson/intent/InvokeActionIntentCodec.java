package cn.geekcity.xiot.spec.codec.fastjson.intent;

import cn.geekcity.xiot.spec.codec.fastjson.operation.ActionOperationCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.operation.ActionOperation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author ouyang
 */
public final class InvokeActionIntentCodec {

    private InvokeActionIntentCodec() {
    }

    public static class Query {

        public static List<OperationIntent<ActionOperation>> decode(JSONArray array) {
            List<OperationIntent<ActionOperation>> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    String did = FastJsonUtil.getStringWithDefault((JSONObject) o, "did", null);
                    String token = FastJsonUtil.getStringWithDefault((JSONObject) o, "token", null);
                    JSONArray actions = ((JSONObject) o).getJSONArray("actions");
                    if (did != null) {
                        if (token != null) {
                            intents.add(new OperationIntent<>(did, token, ActionOperationCodec.QUERY.decode(actions)));
                        } else {
                            intents.add(new OperationIntent<>(did, ActionOperationCodec.QUERY.decode(actions)));
                        }
                    }
                } else if (o instanceof Map) {
                    JSONObject item = (JSONObject) JSONObject.toJSON(o);
                    String did = FastJsonUtil.getStringWithDefault(item, "did", null);
                    String token = FastJsonUtil.getStringWithDefault(item, "token", null);
                    JSONArray actions = ((JSONObject) o).getJSONArray("actions");
                    if (did != null) {
                        if (token != null) {
                            intents.add(new OperationIntent<>(did, token, ActionOperationCodec.QUERY.decode(actions)));
                        } else {
                            intents.add(new OperationIntent<>(did, ActionOperationCodec.QUERY.decode(actions)));
                        }
                    }
                }
            }

            return intents;
        }

        public static JSONArray encode(List<OperationIntent<ActionOperation>> intents) {
            JSONArray array = new JSONArray();

            for (OperationIntent<ActionOperation> x : intents) {
                if (x.isNotError()) {
                    JSONObject o = new JSONObject()
                            .fluentPut("did", x.did())
                            .fluentPut("token", x.token())
                            .fluentPut("actions", ActionOperationCodec.QUERY.encode(x.operations()));
                    array.add(o);
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<OperationIntent<ActionOperation>> decode(JSONArray array) {
            List<OperationIntent<ActionOperation>> intents = new ArrayList<>();

            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                intents.add(decode(item));
            }

            return intents;
        }

        public static OperationIntent<ActionOperation> decode(JSONObject o) {
            String did = FastJsonUtil.getStringWithDefault(o, "did", "");
            int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
            String description = FastJsonUtil.getStringWithDefault(o, "description", "");
            JSONArray actions = o.getJSONArray("actions");
            return (status == 0) ? new OperationIntent<>(did, ActionOperationCodec.RESULT.decode(actions)) : new OperationIntent<>(did, status, description);
        }

        public static JSONArray encode(List<OperationIntent<ActionOperation>> intents) {
            JSONArray array = new JSONArray();

            for (OperationIntent<ActionOperation> x : intents) {
                array.add(encode(x));
            }

            return array;
        }

        public static JSONObject encode(OperationIntent<ActionOperation> intent) {
            JSONObject o = new JSONObject();
            o.put("did", intent.did());
            o.put("status", intent.status());
            if (intent.isCompleted()) {
                o.put("actions", ActionOperationCodec.RESULT.encode(intent.operations()));
            } else {
                o.put("description", intent.description());
            }

            return o;
        }
    }
}
