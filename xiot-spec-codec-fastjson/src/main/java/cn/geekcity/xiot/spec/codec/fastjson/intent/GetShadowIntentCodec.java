package cn.geekcity.xiot.spec.codec.fastjson.intent;

import cn.geekcity.xiot.spec.codec.fastjson.shadow.ShadowCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.intent.GetShadowIntent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
                    String did = FastJsonUtil.getStringWithDefault((JSONObject) o, "did", null);
                    String token = FastJsonUtil.getStringWithDefault((JSONObject) o, "token", null);
                    if (did != null && token != null) {
                        intents.add(new GetShadowIntent(did, token));
                    }
                } else if (o instanceof Map) {
                    JSONObject item = (JSONObject) JSONObject.toJSON(o);
                    String did = FastJsonUtil.getStringWithDefault(item, "did", null);
                    String token = FastJsonUtil.getStringWithDefault(item, "token", null);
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
                            .fluentPut("did", x.did())
                            .fluentPut("token", x.token());
                    array.add(o);
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<GetShadowIntent> decode(JSONArray array) {
            List<GetShadowIntent> intents = new ArrayList<>();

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

        public static GetShadowIntent decode(JSONObject o) {
            String did = FastJsonUtil.getStringWithDefault(o, "did", "");
            int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
            String description = FastJsonUtil.getStringWithDefault(o, "description", "");
            JSONArray array = o.getJSONArray("shadows");
            return (status == 0) ? new GetShadowIntent(did, ShadowCodec.decode(array)) : new GetShadowIntent(did, status, description);
        }

        public static JSONArray encode(List<GetShadowIntent> intents) {
            JSONArray array = new JSONArray();

            for (GetShadowIntent x : intents) {
                array.add(encode(x));
            }

            return array;
        }

        public static JSONObject encode(GetShadowIntent context) {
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
