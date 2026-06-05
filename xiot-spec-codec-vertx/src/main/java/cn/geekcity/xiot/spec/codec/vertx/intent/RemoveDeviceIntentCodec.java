package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.intent.RemoveDeviceIntent;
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
public final class RemoveDeviceIntentCodec {

    private RemoveDeviceIntentCodec() {
    }

    public static class Query {

        public static List<RemoveDeviceIntent> decode(JsonArray array) {
            List<RemoveDeviceIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JsonObject) {
                    String did = ((JsonObject) o).getString("did", null);
                    if (did != null) {
                        intents.add(new RemoveDeviceIntent(did));
                    }
                } else if (o instanceof String) {
                    String did = (String)o;
                    intents.add(new RemoveDeviceIntent(did));
                }
            }

            return intents;
        }

        public static JsonArray encode(Collection<RemoveDeviceIntent> list) {
            List<JsonObject> children = list.stream()
                    .filter(AbstractStatus::isNotError)
                    .map(x -> new JsonObject().put("did", x.did()))
                    .collect(Collectors.toList());

            return new JsonArray(children);
        }
    }

    public static class Result {

        public static List<RemoveDeviceIntent> decode(JsonArray array) {
            List<RemoveDeviceIntent> intents = new ArrayList<>();

            array.forEach(device -> {
                if (device instanceof JsonObject) {
                    intents.add(decode((JsonObject)device));
                }
            });

            return intents;
        }

        public static RemoveDeviceIntent decode(JsonObject o) {
            String did = o.getString("did", "");
            int status = o.getInteger("status", 0);
            String description = o.getString("description", "");
            return new RemoveDeviceIntent(did, status, description);
        }

        public static JsonArray encode(Collection<RemoveDeviceIntent> intents) {
            List<JsonObject> list = intents.stream()
                    .map(Result::encode)
                    .collect(Collectors.toList());

            return new JsonArray(list);
        }

        public static JsonObject encode(RemoveDeviceIntent intent) {
            JsonObject o = new JsonObject();
            o.put("did", intent.did());
            o.put("status", intent.status());
            if (intent.isError()) {
                o.put("description", intent.description());
            }

            return o;
        }
    }
}
