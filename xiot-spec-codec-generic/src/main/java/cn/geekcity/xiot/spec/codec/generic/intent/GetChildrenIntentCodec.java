package cn.geekcity.xiot.spec.codec.generic.intent;

import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.codec.generic.device.DeviceCodec;
import cn.geekcity.xiot.spec.intent.GetChildrenIntent;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class GetChildrenIntentCodec {

    private GetChildrenIntentCodec() {
    }

    public static class Query {

        public static List<GetChildrenIntent> decode(JSONArray array) {
            List<GetChildrenIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    String did = ((JSONObject) o).optString("did", null);
                    String token = ((JSONObject) o).optString("token", null);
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

        public static JSONArray encode(List<GetChildrenIntent> intents) {
            JSONArray array = new JSONArray();

            for (GetChildrenIntent x : intents) {
                if (x.isNotError()) {
                    array.put(new JSONObject().put("did", x.did()).put("token", x.token()));
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<GetChildrenIntent> decode(JSONArray array) {
            List<GetChildrenIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    intents.add(decode((JSONObject)o));
                }
            }

            return intents;
        }

        private static GetChildrenIntent decode(JSONObject o) {
            String did = o.optString("did", "");
            int status = o.optInt("status", 0);
            String token = o.optString("token", null);
            String description = o.optString("description", "");
            JSONArray array = o.optJSONArray("children");
            List<Device> children = DeviceCodec.decode(array);

            GetChildrenIntent intent = (status == 0) ? new GetChildrenIntent(did, children) : new GetChildrenIntent(did, status, description);
            intent.token(token);
            return intent;
        }

        public static JSONArray encode(List<GetChildrenIntent> intents) {
            JSONArray array = new JSONArray();

            for (GetChildrenIntent x : intents) {
                array.put(encode(x));
            }

            return array;
        }

        private static JSONObject encode(GetChildrenIntent intent) {
            JSONObject o = new JSONObject();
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
