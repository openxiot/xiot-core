package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.codec.vertx.operation.ActionOperationCodec;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.operation.ActionOperation;
import cn.geekcity.xiot.spec.status.AbstractStatus;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class InvokeActionIntentCodec {

    private InvokeActionIntentCodec() {
    }

    public static class Query {

        public static List<OperationIntent<ActionOperation>> decode(JsonArray array) {
            List<OperationIntent<ActionOperation>> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JsonObject) {
                    String did = ((JsonObject) o).getString("did", null);
                    String token = ((JsonObject) o).getString("token", null);
                    JsonArray actions = ((JsonObject) o).getJsonArray("actions", new JsonArray());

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

        public static JsonArray encode(Collection<OperationIntent<ActionOperation>> list) {
            List<JsonObject> children = list.stream()
                    .filter(AbstractStatus::isNotError)
                    .map(x -> new JsonObject().put("did", x.did()).put("token", x.token()).put("actions", ActionOperationCodec.QUERY.encode(x.operations())))
                    .collect(Collectors.toList());

            return new JsonArray(children);
        }
    }

    public static class Result {

        public static List<OperationIntent<ActionOperation>> decode(JsonArray array) {
            List<OperationIntent<ActionOperation>> intents = new ArrayList<>();

            array.forEach(device -> {
                if (device instanceof JsonObject) {
                    intents.add(decode((JsonObject)device));
                }
            });

            return intents;
        }

        public static OperationIntent<ActionOperation> decode(JsonObject o) {
            String did = o.getString("did", "");
            int status = o.getInteger("status", 0);
            String description = o.getString("description", "");
            JsonArray actions = o.getJsonArray("actions", new JsonArray());
            return (status == 0) ? new OperationIntent<>(did, ActionOperationCodec.RESULT.decode(actions)) : new OperationIntent<>(did, status, description);
        }

        public static JsonArray encode(Collection<OperationIntent<ActionOperation>> intents) {
            List<JsonObject> list = intents.stream()
                    .map(Result::encode)
                    .collect(Collectors.toList());

            return new JsonArray(list);
        }

        public static JsonObject encode(OperationIntent<ActionOperation> intent) {
            JsonObject o = new JsonObject();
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
