package cn.geekcity.xiot.spec.codec.generic.intent;

import cn.geekcity.xiot.spec.intent.CheckTokenIntent;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class CheckTokenIntentCodec {

    private CheckTokenIntentCodec() {
    }

    public static class Query {

        public static List<CheckTokenIntent> decode(JSONArray array) {
            List<CheckTokenIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    String did = ((JSONObject) o).optString("did", null);
                    String token = ((JSONObject) o).optString("token", null);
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

        public static JSONArray encode(List<CheckTokenIntent> intents) {
            JSONArray array = new JSONArray();

            for (CheckTokenIntent x : intents) {
                if (x.isNotError()) {
                    array.put(new JSONObject().put("did", x.did()).put("token", x.token()));
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<CheckTokenIntent> decode(JSONArray array) {
            List<CheckTokenIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    intents.add(decode((JSONObject)o));
                }
            }

            return intents;
        }

        private static CheckTokenIntent decode(JSONObject o) {
            String did = o.optString("did", "");
            String token = o.optString("token", null);
            int status = o.optInt("status", 0);
            String description = o.optString("description", "");
            return new CheckTokenIntent(did, token, status, description);
        }

        public static JSONArray encode(List<CheckTokenIntent> intents) {
            JSONArray array = new JSONArray();

            for (CheckTokenIntent x : intents) {
                array.put(encode(x));
            }

            return array;
        }

        private static JSONObject encode(CheckTokenIntent intent) {
            JSONObject o = new JSONObject();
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
