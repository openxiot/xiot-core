package cn.geekcity.xiot.spec.codec.generic.intent;

import cn.geekcity.xiot.spec.codec.generic.summary.SummaryCodec;
import cn.geekcity.xiot.spec.intent.GetSummaryIntent;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class GetSummaryIntentCodec {

    private GetSummaryIntentCodec() {
    }

    public static class Query {

        public static List<GetSummaryIntent> decode(JSONArray array) {
            List<GetSummaryIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    String did = ((JSONObject) o).optString("did", null);
                    String token = ((JSONObject) o).optString("token", null);
                    if (did != null && token != null) {
                        intents.add(new GetSummaryIntent(did, token));
                    }
                } else if (o instanceof String) {
                    String did = (String)o;
                    intents.add(new GetSummaryIntent(did));
                }
            }
            return intents;
        }

        public static JSONArray encode(List<GetSummaryIntent> intents) {
            JSONArray array = new JSONArray();

            for (GetSummaryIntent x : intents) {
                if (x.isNotError()) {
                    JSONObject o = new JSONObject()
                            .put("did", x.did())
                            .put("token", x.token());
                    array.put(o);
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<GetSummaryIntent> decode(JSONArray array) {
            List<GetSummaryIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    intents.add(decode((JSONObject)o));
                }
            }

            return intents;
        }

        private static GetSummaryIntent decode(JSONObject o) {
            String did = o.optString("did", "");
            int status = o.optInt("status", 0);
            String description = o.optString("description", "");
            JSONObject summary = o.optJSONObject("summary");
            return (status == 0) ? new GetSummaryIntent(did, SummaryCodec.decode(summary)) : new GetSummaryIntent(did, status, description);
        }

        public static JSONArray encode(List<GetSummaryIntent> intents) {
            JSONArray array = new JSONArray();

            for (GetSummaryIntent x : intents) {
                array.put(encode(x));
            }

            return array;
        }

        private static JSONObject encode(GetSummaryIntent intent) {
            JSONObject o = new JSONObject();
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
