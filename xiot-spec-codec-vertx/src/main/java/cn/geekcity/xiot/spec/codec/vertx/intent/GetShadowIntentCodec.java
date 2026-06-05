package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.codec.vertx.shadow.ShadowCodec;
import cn.geekcity.xiot.spec.intent.GetShadowIntent;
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
public final class GetShadowIntentCodec {

    private GetShadowIntentCodec() {
    }

    public static class Query {

        public static List<GetShadowIntent> decode(JsonArray array) {
            List<GetShadowIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JsonObject) {
                    String did = ((JsonObject) o).getString("did", null);
                    String token = ((JsonObject) o).getString("token", null);
                    if (did != null && token != null) {
                        intents.add(new GetShadowIntent(did, token));
                    }
                } else if (o instanceof String) {
                    String did = (String)o;
                    intents.add(new GetShadowIntent(did));
                }
            }

            return intents;
        }

        public static JsonArray encode(Collection<GetShadowIntent> list) {
            List<JsonObject> children = list.stream()
                    .filter(AbstractStatus::isNotError)
                    .map(x -> new JsonObject().put("did", x.did()).put("token", x.token()))
                    .collect(Collectors.toList());

            return new JsonArray(children);
        }
    }

    public static class Result {

        public static List<GetShadowIntent> decode(JsonArray array) {
            List<GetShadowIntent> intents = new ArrayList<>();

            array.forEach(device -> {
                if (device instanceof JsonObject) {
                    intents.add(decode((JsonObject)device));
                }
            });

            return intents;
        }

        public static GetShadowIntent decode(JsonObject o) {
            String did = o.getString("did", "");
            int status = o.getInteger("status", 0);
            String description = o.getString("description", "");
            JsonArray array = o.getJsonArray("shadows", null);
            return (status == 0) ? new GetShadowIntent(did, ShadowCodec.decode(array)) : new GetShadowIntent(did, status, description);
        }

        public static JsonArray encode(Collection<GetShadowIntent> intents) {
            List<JsonObject> list = intents.stream()
                    .map(Result::encode)
                    .collect(Collectors.toList());

            return new JsonArray(list);
        }

        public static JsonObject encode(GetShadowIntent context) {
            JsonObject o = new JsonObject();
            o.put("did", context.did());
            o.put("status", context.status());
            if (context.isCompleted()) {
                o.put("shadows", ShadowCodec.encode(context.shadows()));
            } else {
                o.put("description", context.description());
            }

            return o;
        }
    }
}
