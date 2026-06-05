package cn.geekcity.xiot.spec.codec.generic.intent;

import cn.geekcity.xiot.spec.codec.generic.operation.ActionOperationCodec;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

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
                    String did = ((JSONObject) o).optString("did", null);
                    String token = ((JSONObject) o).optString("token", null);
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
                            .put("did", x.did())
                            .put("token", x.token())
                            .put("actions", ActionOperationCodec.QUERY.encode(x.operations()));
                    array.put(o);
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<OperationIntent<ActionOperation>> decode(JSONArray array) {
            List<OperationIntent<ActionOperation>> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    intents.add(decode((JSONObject)o));
                }
            }

            return intents;
        }

        private static OperationIntent<ActionOperation> decode(JSONObject o) {
            String did = o.optString("did", "");
            int status = o.optInt("status", 0);
            String description = o.optString("description", "");
            JSONArray actions = o.optJSONArray("actions");
            return (status == 0) ? new OperationIntent<>(did, ActionOperationCodec.RESULT.decode(actions)) : new OperationIntent<ActionOperation>(did, status, description);
        }

        public static JSONArray encode(List<OperationIntent<ActionOperation>> intents) {
            JSONArray array = new JSONArray();

            for (OperationIntent<ActionOperation> x : intents) {
                array.put(encode(x));
            }

            return array;
        }

        private static JSONObject encode(OperationIntent<ActionOperation> intent) {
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
