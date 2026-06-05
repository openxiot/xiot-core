package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.intent.GetSummaryIntent;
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
public final class GetSummaryIntentCodec {

    private GetSummaryIntentCodec() {
    }

    public static class Query {

        public static List<GetSummaryIntent> decode(JsonArray array) {
            List<GetSummaryIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JsonObject) {
                    intents.add(decode((JsonObject)o));
                } else if (o instanceof String) {
                    String did = (String)o;
                    intents.add(new GetSummaryIntent(did));
                }
            }

            return intents;
        }

        public static GetSummaryIntent decode(JsonObject o) {
            String did = o.getString("did", null);
            String token = o.getString("token", null);
            return new GetSummaryIntent(did, token);
        }

        public static JsonArray encode(Collection<GetSummaryIntent> list) {
            List<JsonObject> children = list.stream()
                    .filter(AbstractStatus::isNotError)
                    .map(x -> new JsonObject().put("did", x.did()).put("token", x.token()))
                    .collect(Collectors.toList());

            return new JsonArray(children);
        }

        public static JsonObject encode(GetSummaryIntent intent) {
            return new JsonObject().put("did", intent.did()).put("token", intent.token());
        }
    }

    public static class Result {

        public static List<GetSummaryIntent> decode(JsonArray array) {
            List<GetSummaryIntent> intents = new ArrayList<>();

            array.forEach(device -> {
                if (device instanceof JsonObject) {
                    intents.add(decode((JsonObject)device));
                }
            });

            return intents;
        }

        public static GetSummaryIntent decode(JsonObject o) {
            String did = o.getString("did", "");
            int status = o.getInteger("status", 0);
            String description = o.getString("description", "");
            JsonObject summary = o.getJsonObject("summary", new JsonObject());
            return (status == 0) ? new GetSummaryIntent(did, SummaryCodec.decode(summary)) : new GetSummaryIntent(did, status, description);
        }

        public static JsonArray encode(Collection<GetSummaryIntent> intents) {
            List<JsonObject> list = intents.stream()
                    .map(Result::encode)
                    .collect(Collectors.toList());

            return new JsonArray(list);
        }

        public static JsonObject encode(GetSummaryIntent intent) {
            JsonObject o = new JsonObject();
            o.put("did", intent.did());
            o.put("status", intent.status());
            if (intent.isCompleted()) {
                o.put("summary", SummaryCodec.encode(intent.summary()));
            } else {
                o.put("description", intent.description());
            }

            return o;
        }
    }
}
