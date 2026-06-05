package cn.geekcity.xiot.spec.codec.fastjson.intent;

import cn.geekcity.xiot.spec.codec.fastjson.summary.SummaryCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.intent.GetSummaryIntent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
                    String did = FastJsonUtil.getStringWithDefault((JSONObject) o, "did", null);
                    String token = FastJsonUtil.getStringWithDefault((JSONObject) o, "token", null);
                    if (did != null && token != null) {
                        intents.add(new GetSummaryIntent(did, token));
                    }
                } else if (o instanceof Map) {
                  JSONObject item = (JSONObject) JSONObject.toJSON(o);
                    String did = FastJsonUtil.getStringWithDefault(item, "did", null);
                    String token = FastJsonUtil.getStringWithDefault(item, "token", null);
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
                            .fluentPut("did", x.did())
                            .fluentPut("token", x.token());
                    array.add(o);
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<GetSummaryIntent> decode(JSONArray array) {
            List<GetSummaryIntent> intents = new ArrayList<>();

            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                intents.add(decode(item));
            }

            return intents;
        }

        public static GetSummaryIntent decode(JSONObject o) {
            String did = FastJsonUtil.getStringWithDefault(o, "did", "");
            int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
            String description = FastJsonUtil.getStringWithDefault(o, "description", "");
            JSONObject summary = o.getJSONObject("summary");
            return (status == 0) ? new GetSummaryIntent(did, SummaryCodec.decode(summary)) : new GetSummaryIntent(did, status, description);
        }

        public static JSONArray encode(List<GetSummaryIntent> intents) {
            JSONArray array = new JSONArray();

            for (GetSummaryIntent x : intents) {
                array.add(encode(x));
            }

            return array;
        }

        public static JSONObject encode(GetSummaryIntent intent) {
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
