package cn.geekcity.xiot.spec.codec.vertx.intent;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.codec.vertx.device.DeviceCodec;
import cn.geekcity.xiot.spec.intent.GetChildrenIntent;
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
public final class GetChildrenIntentCodec {

    private GetChildrenIntentCodec() {
    }

    public static class Query {

        public static List<GetChildrenIntent> decode(JsonArray array) {
            List<GetChildrenIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JsonObject) {
                    String did = ((JsonObject) o).getString("did", null);
                    String token = ((JsonObject) o).getString("token", null);
                    if (did != null && token != null) {
                        intents.add(new GetChildrenIntent(did, token));
                    }
                } else if (o instanceof String) {
                    String did = (String)o;
                    intents.add(new GetChildrenIntent(did));
                }
            }

            return intents;
        }

        public static JsonArray encode(Collection<GetChildrenIntent> list) {
            List<JsonObject> children = list.stream()
                    .filter(AbstractStatus::isNotError)
                    .map(x -> new JsonObject().put("did", x.did()).put("token", x.token()))
                    .collect(Collectors.toList());

            return new JsonArray(children);
        }
    }

    public static class Result {

        public static List<GetChildrenIntent> decode(JsonArray array) {
            List<GetChildrenIntent> intents = new ArrayList<>();

            array.forEach(device -> {
                if (device instanceof JsonObject) {
                    intents.add(decode((JsonObject)device));
                }
            });

            return intents;
        }

        public static GetChildrenIntent decode(JsonObject o) {
            String did = o.getString("did", "");
            String token = o.getString("token", null);
            int status = o.getInteger("status", 0);
            String description = o.getString("description", "");
            JsonArray array = o.getJsonArray("children", new JsonArray());
            List<Device> children = DeviceCodec.decode(array);
            GetChildrenIntent intent = (status == 0) ? new GetChildrenIntent(did, children) : new GetChildrenIntent(did, status, description);
            intent.token(token);
            return intent;
        }

        public static JsonArray encode(Collection<GetChildrenIntent> intents) {
            List<JsonObject> list = intents.stream()
                    .map(Result::encode)
                    .collect(Collectors.toList());

            return new JsonArray(list);
        }

        public static JsonObject encode(GetChildrenIntent intent) {
            JsonObject o = new JsonObject();
            o.put("did", intent.did());

            if (intent.token() != null) {
                o.put("token", intent.token());
            }

            o.put("status", intent.status());
            if (intent.isCompleted()) {
                o.put("children", DeviceCodec.encode(intent.children()));
            } else {
                o.put("description", intent.description());
            }

            return o;
        }
    }
}
