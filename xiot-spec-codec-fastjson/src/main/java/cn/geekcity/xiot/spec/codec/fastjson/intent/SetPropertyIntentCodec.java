package cn.geekcity.xiot.spec.codec.fastjson.intent;

import cn.geekcity.xiot.spec.codec.fastjson.operation.PropertyOperationCodec;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.intent.OperationIntent;
import cn.geekcity.xiot.spec.operation.PropertyOperation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public final class SetPropertyIntentCodec {

    private SetPropertyIntentCodec() {
    }

    public static class Query {

        public static List<OperationIntent<PropertyOperation>> decode(JSONArray array) {
            List<OperationIntent<PropertyOperation>> intents = new ArrayList<>();

            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else if (o instanceof Map) {
                    item = (JSONObject) JSONObject.toJSON(o);
                } else {
                    continue;
                }

                String did = FastJsonUtil.getStringWithDefault(item, "did", null);
                String token = FastJsonUtil.getStringWithDefault(item, "token", null);
                JSONArray properties = item.getJSONArray("properties");
                if (did != null) {
                    if (token != null) {
                        intents.add(new OperationIntent<>(did, token, PropertyOperationCodec.Set.QUERY.decode(properties)));
                    } else {
                        intents.add(new OperationIntent<>(did, PropertyOperationCodec.Set.QUERY.decode(properties)));
                    }
                }
            }

            return intents;
        }

        public static JSONArray encode(List<OperationIntent<PropertyOperation>> intents) {
            JSONArray array = new JSONArray();

            for (OperationIntent<PropertyOperation> x : intents) {
                if (x.isNotError()) {
                    JSONArray operations = PropertyOperationCodec.Set.QUERY.encode(x.operations());

                    List<Object> nonNull = operations.stream().filter(Objects::nonNull).collect(Collectors.toList());

                    if (nonNull.isEmpty()) {
                        continue;
                    }

                    JSONObject o = new JSONObject()
                            .fluentPut("did", x.did())
                            .fluentPut("token", x.token())
                            .fluentPut("properties", new JSONArray(nonNull));
                    array.add(o);
                }
            }

            return array;
        }
    }

    public static class Result {

        public static List<OperationIntent<PropertyOperation>> decode(JSONArray array) {
            List<OperationIntent<PropertyOperation>> intents = new ArrayList<>();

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

        public static OperationIntent<PropertyOperation> decode(JSONObject o) {
            String did = FastJsonUtil.getStringWithDefault(o, "did", "");
            int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
            String description = FastJsonUtil.getStringWithDefault(o, "description", "");
            JSONArray properties = o.getJSONArray("properties");
            return (status == 0) ? new OperationIntent<>(did, PropertyOperationCodec.Set.RESULT.decode(properties)) : new OperationIntent<>(did, status, description);
        }

        public static JSONArray encode(List<OperationIntent<PropertyOperation>> intents) {
            JSONArray array = new JSONArray();

            for (OperationIntent<PropertyOperation> x : intents) {
                array.add(encode(x));
            }

            return array;
        }

        public static JSONObject encode(OperationIntent<PropertyOperation> intent) {
            JSONObject o = new JSONObject();
            o.put("did", intent.did());
            o.put("status", intent.status());
            if (intent.isCompleted()) {
                o.put("properties", PropertyOperationCodec.Set.RESULT.encode(intent.operations()));
            } else {
                o.put("description", intent.description());
            }

            return o;
        }
    }
}
