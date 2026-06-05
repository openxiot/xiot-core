package cn.geekcity.xiot.spec.codec.generic.intent;

import cn.geekcity.xiot.spec.codec.generic.shadow.ShadowCodec;
import cn.geekcity.xiot.spec.intent.GetShadowIntent;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class GetShadowIntentCodec {

    private GetShadowIntentCodec() {
    }

    public static class Query {

        public static List<GetShadowIntent> decode(JSONArray array) {
            List<GetShadowIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    String did = ((JSONObject) o).optString("did", null);
                    String token = ((JSONObject) o).optString("token", null);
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

        public static JSONArray encode(List<GetShadowIntent> intents) {
            JSONArray array = new JSONArray();

            for (GetShadowIntent x : intents) {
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

        public static List<GetShadowIntent> decode(JSONArray array) {
            List<GetShadowIntent> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    intents.add(decode((JSONObject)o));
                }
            }

            return intents;
        }

        private static GetShadowIntent decode(JSONObject o) {
            String did = o.optString("did", "");
            int status = o.optInt("status", 0);
            String description = o.optString("description", "");
            JSONArray array = o.optJSONArray("shadows");
            return (status == 0) ? new GetShadowIntent(did, ShadowCodec.decode(array)) : new GetShadowIntent(did, status, description);
        }

        public static JSONArray encode(List<GetShadowIntent> intents) {
            JSONArray array = new JSONArray();

            for (GetShadowIntent x : intents) {
                array.put(encode(x));
            }

            return array;
        }

        private static JSONObject encode(GetShadowIntent context) {
            JSONObject o = new JSONObject();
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
