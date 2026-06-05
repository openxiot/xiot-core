package cn.geekcity.xiot.spec.codec.generic.intent;

import cn.geekcity.xiot.spec.codec.generic.operation.PropertyOperationCodec;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.operation.PropertyOperation;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public final class GetPropertyIntentCodec {

    private GetPropertyIntentCodec() {
    }

    public static class Query {

        public static List<OperationIntent<PropertyOperation>> decode(JSONArray array) {
            List<OperationIntent<PropertyOperation>> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    String did = ((JSONObject) o).optString("did", null);
                    String token = ((JSONObject) o).optString("token", null);
                    JSONArray properties = ((JSONObject) o).getJSONArray("properties");
                    if (did != null) {
                        if (token != null) {
                            intents.add(new OperationIntent<>(did, token, PropertyOperationCodec.Get.QUERY.decode(properties)));
                        } else {
                            intents.add(new OperationIntent<>(did, PropertyOperationCodec.Get.QUERY.decode(properties)));
                        }
                    }
                }
            }

            return intents;
        }

        public static JSONArray encode(List<OperationIntent<PropertyOperation>> intents) {
            JSONArray array = new JSONArray();

            for (OperationIntent<PropertyOperation> x : intents) {
                if (x.isNotError()) {

                    JSONArray jsonArray = PropertyOperationCodec.Get.QUERY.encode(x.operations());
                    List<Object> properties = new ArrayList<>();

                    for (Object property : jsonArray.toList()) {
                        if (property != null) {
                            properties.add(property);
                        }
                    }

                    if (!properties.isEmpty()) {
                        JSONObject o = new JSONObject()
                                .put("did", x.did())
                                .put("token", x.token())
                                .put("properties", new JSONArray(properties));
                        array.put(o);
                    }
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<OperationIntent<PropertyOperation>> decode(JSONArray array) {
            List<OperationIntent<PropertyOperation>> intents = new ArrayList<>();

            for (Object o : array) {
                if (o instanceof JSONObject) {
                    intents.add(decode((JSONObject)o));
                }
            }

            return intents;
        }

        private static OperationIntent<PropertyOperation> decode(JSONObject o) {
            String did = o.optString("did", "");
            int status = o.optInt("status", 0);
            String description = o.optString("description", "");
            JSONArray properties = o.optJSONArray("properties");
            return (status == 0) ? new OperationIntent<>(did, PropertyOperationCodec.Get.RESULT.decode(properties)) : new OperationIntent<PropertyOperation>(did, status, description);
        }

        public static JSONArray encode(List<OperationIntent<PropertyOperation>> intents) {
            JSONArray array = new JSONArray();

            for (OperationIntent<PropertyOperation> x : intents) {
                array.put(encode(x));
            }

            return array;
        }

        private static JSONObject encode(OperationIntent<PropertyOperation> intent) {
            JSONObject o = new JSONObject();
            o.put("did", intent.did());
            o.put("status", intent.status());
            if (intent.isCompleted()) {
                o.put("properties", PropertyOperationCodec.Get.RESULT.encode(intent.operations()));
            } else {
                o.put("description", intent.description());
            }

            return o;
        }
    }
}
