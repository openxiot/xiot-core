package cn.geekcity.xiot.spec.codec.fastjson.intent;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.intent.CheckTokenIntent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
                    String did = FastJsonUtil.getStringWithDefault((JSONObject) o, "did", null);
                    String token = FastJsonUtil.getStringWithDefault((JSONObject) o, "token", null);
                    if (did != null && token != null) {
                        intents.add(new CheckTokenIntent(did, token));
                    }
                } else if (o instanceof Map) {
                    JSONObject item = (JSONObject) JSONObject.toJSON(o);
                    String did = FastJsonUtil.getStringWithDefault(item, "did", null);
                    String token = FastJsonUtil.getStringWithDefault(item, "token", null);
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
                    array.add(new JSONObject().fluentPut("did", x.did()).fluentPut("token", x.token()));
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<CheckTokenIntent> decode(JSONArray array) {
            List<CheckTokenIntent> intents = new ArrayList<>();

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

        public static CheckTokenIntent decode(JSONObject o) {
            String did = FastJsonUtil.getStringWithDefault(o, "did", "");
            String token = FastJsonUtil.getStringWithDefault(o, "token", null);
            int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
            String description = FastJsonUtil.getStringWithDefault(o, "description", "");
            return new CheckTokenIntent(did, token, status, description);
        }

        public static JSONArray encode(List<CheckTokenIntent> intents) {
            JSONArray array = new JSONArray();

            for (CheckTokenIntent x : intents) {
                array.add(encode(x));
            }

            return array;
        }

        public static JSONObject encode(CheckTokenIntent intent) {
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
