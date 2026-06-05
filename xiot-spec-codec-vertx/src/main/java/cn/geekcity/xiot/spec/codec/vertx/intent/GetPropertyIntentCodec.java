package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.codec.vertx.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class GetPropertyIntentCodec {

    private GetPropertyIntentCodec() {
    }

    public static class Query {

        public static List<OperationIntent<PropertyOperation>> decode(JsonArray array) {
            List<OperationIntent<PropertyOperation>> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JsonObject) {
                    String did = ((JsonObject) o).getString("did", null);
                    String token = ((JsonObject) o).getString("token", null);
                    JsonArray properties = ((JsonObject) o).getJsonArray("properties", new JsonArray());

                    if (did != null) {
                        if (token != null) {
                            intents.add(new OperationIntent<>(did, token, PropertyOperationCodec.Get.QUERY.decode(properties)));
                        } else {
                            intents.add(new OperationIntent<>(did, PropertyOperationCodec.Get.QUERY.decode(properties)));
                        }
                    }
                }
            }

            return intents;
        }

        public static JsonArray encode(Collection<OperationIntent<PropertyOperation>> list) {
            List<JsonObject> children = new ArrayList<>();

            for (OperationIntent<PropertyOperation> intent : list) {
                if (intent.isNotError()) {
                    List<Object> properties = PropertyOperationCodec.Get.QUERY.encode(intent.operations()).stream().filter(Objects::nonNull).collect(Collectors.toList());
                    if (!properties.isEmpty()) {
                        JsonObject object = new JsonObject().put("did", intent.did()).put("token", intent.token());
                        object.put("properties", new JsonArray(properties));
                        children.add(object);
                    }
                }
            }

            return new JsonArray(children);
        }
    }

    public static class Result {

        public static List<OperationIntent<PropertyOperation>> decode(JsonArray array) {
            List<OperationIntent<PropertyOperation>> intents = new ArrayList<>();

            array.forEach(device -> {
                if (device instanceof JsonObject) {
                    intents.add(decode((JsonObject)device));
                }
            });

            return intents;
        }

        public static OperationIntent<PropertyOperation> decode(JsonObject o) {
            String did = o.getString("did", "");
            int status = o.getInteger("status", 0);
            String description = o.getString("description", "");
            JsonArray properties = o.getJsonArray("properties", new JsonArray());
            return (status == 0) ? new OperationIntent<>(did, PropertyOperationCodec.Get.RESULT.decode(properties)) : new OperationIntent<>(did, status, description);
        }

        public static JsonArray encode(Collection<OperationIntent<PropertyOperation>> intents) {
            List<JsonObject> list = intents.stream()
                    .map(Result::encode)
                    .collect(Collectors.toList());

            return new JsonArray(list);
        }

        public static JsonObject encode(OperationIntent<PropertyOperation> intent) {
            JsonObject o = new JsonObject();
            o.put("did", intent.did());
            o.put("status", intent.status());
            if (intent.isCompleted()) {
                o.put("properties", PropertyOperationCodec.Get.RESULT.encode(intent.operations()));
            } else {
                o.put("description", intent.description());
            }

            return o;
        }
    }
}
