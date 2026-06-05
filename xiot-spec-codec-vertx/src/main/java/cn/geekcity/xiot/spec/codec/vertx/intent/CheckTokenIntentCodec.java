package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.intent.CheckTokenIntent;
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
public final class CheckTokenIntentCodec {

    private CheckTokenIntentCodec() {
    }

    public static class Query {

        public static List<CheckTokenIntent> decode(JsonArray array) {
            List<CheckTokenIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JsonObject) {
                    String did = ((JsonObject) o).getString("did", null);
                    String token = ((JsonObject) o).getString("token", null);
                    if (did != null && token != null) {
                        intents.add(new CheckTokenIntent(did, token));
                    }
                } else if (o instanceof String) {
                    String did = (String)o;
                    intents.add(new CheckTokenIntent(did));
                }
            }

            return intents;
        }

        public static JsonArray encode(Collection<CheckTokenIntent> list) {
            List<JsonObject> children = list.stream()
                    .filter(AbstractStatus::isNotError)
                    .map(x -> new JsonObject().put("did", x.did()).put("token", x.token()))
                    .collect(Collectors.toList());

            return new JsonArray(children);
        }
    }

    public static class Result {

        public static List<CheckTokenIntent> decode(JsonArray array) {
            List<CheckTokenIntent> intents = new ArrayList<>();

            array.forEach(device -> {
                if (device instanceof JsonObject) {
                    intents.add(decode((JsonObject)device));
                }
            });

            return intents;
        }

        public static CheckTokenIntent decode(JsonObject o) {
            String did = o.getString("did", "");
            String token = o.getString("token", null);
            int status = o.getInteger("status", 0);
            String description = o.getString("description", "");
            return new CheckTokenIntent(did, token, status, description);
        }

        public static JsonArray encode(Collection<CheckTokenIntent> intents) {
            List<JsonObject> list = intents.stream()
                    .map(Result::encode)
                    .collect(Collectors.toList());

            return new JsonArray(list);
        }

        public static JsonObject encode(CheckTokenIntent intent) {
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
