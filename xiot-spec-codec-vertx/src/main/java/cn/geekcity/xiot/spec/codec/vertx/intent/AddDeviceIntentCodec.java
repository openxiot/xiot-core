package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.intent.AddDeviceIntent;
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
public final class AddDeviceIntentCodec {

    private AddDeviceIntentCodec() {
    }

    public static class Query {

        public static List<AddDeviceIntent> decode(JsonArray array) {
            List<AddDeviceIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JsonObject) {
                    String did = ((JsonObject) o).getString("did", null);
                    String token = ((JsonObject) o).getString("token", null);
                    if (did != null && token != null) {
                        intents.add(new AddDeviceIntent(did, token));
                    }
                } else if (o instanceof String) {
                    String did = (String)o;
                    intents.add(new AddDeviceIntent(did));
                }
            }

            return intents;
        }

        public static JsonArray encode(Collection<AddDeviceIntent> list) {
            List<JsonObject> children = list.stream()
                    .filter(AbstractStatus::isNotError)
                    .map(x -> new JsonObject().put("did", x.did()).put("token", x.token()))
                    .collect(Collectors.toList());

            return new JsonArray(children);
        }
    }

    public static class Result {

        public static List<AddDeviceIntent> decode(JsonArray array) {
            List<AddDeviceIntent> intents = new ArrayList<>();

            array.forEach(device -> {
                if (device instanceof JsonObject) {
                    intents.add(decode((JsonObject)device));
                }
            });

            return intents;
        }

        public static AddDeviceIntent decode(JsonObject o) {
            String did = o.getString("did", "");
            int status = o.getInteger("status", 0);
            String token = o.getString("token", null);
            String description = o.getString("description", "");

            AddDeviceIntent intent = new AddDeviceIntent(did, token);
            intent.status(status).description(description);
            return intent;
        }

        public static JsonArray encode(Collection<AddDeviceIntent> intents) {
            List<JsonObject> list = intents.stream()
                    .map(Result::encode)
                    .collect(Collectors.toList());

            return new JsonArray(list);
        }

        public static JsonObject encode(AddDeviceIntent intent) {
            JsonObject o = new JsonObject();
            o.put("did", intent.did());

            if (intent.token() != null) {
                o.put("token", intent.token());
            }

            o.put("status", intent.status());

            if (intent.isError()) {
                o.put("description", intent.description());
            }

            return o;
        }
    }
}
