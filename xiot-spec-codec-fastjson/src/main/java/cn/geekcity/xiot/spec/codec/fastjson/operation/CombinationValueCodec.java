package cn.geekcity.xiot.spec.codec.fastjson.operation;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CombinationValueCodec {

    private CombinationValueCodec() {
    }

    public static Map<Integer, Object> decode(JSONArray array) {
        Map<Integer, Object> members = new HashMap<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    Integer piid = ((JSONObject) o).getInteger("piid");
                    Object value = ((JSONObject) o).getOrDefault("value", null);

                    // piid和value都取不到，则此组合值无效，应该是一个属性值列表
                    if (piid == null || value == null) {
                        return null;
                    }

                    // 支持组合属性嵌套解析
                    if (value instanceof JSONArray) {
                        JSONArray jsonArray = (JSONArray) value;
                        value = decode(jsonArray);
                    } else if (value instanceof JSONObject) {
                        JSONObject jsonObject = (JSONObject) value;
                        value = decode(jsonObject);
                    }

                    members.put(piid, value);
                } else {
                    // 不是对象，则此组合值无效，应该是一个属性值列表
                    return null;
                }
            }
        }

        return members;
    }

    public static Map<Integer, Object> decode(JSONObject o) {
        Map<Integer, Object> members = new HashMap<>();

        for (Map.Entry<String, Object> entry : o.entrySet()) {
            String piid = entry.getKey().substring(1);
            Object value = entry.getValue();

            if (value instanceof Map<?, ?>) {
                Map<String, Object> map = (Map<String, Object>) value;
                JSONObject jsonObject = new JSONObject(map);
                value = decode(jsonObject);
            } else if (value instanceof List<?>) {
                List<Object> list = (List<Object>) value;
                JSONArray jsonArray = new JSONArray(list);
                value = decode(jsonArray);
            }

            members.put(Integer.parseInt(piid), value);
        }

        return members;
    }

    public static Object encode(Map<Integer, Object> members) {
        return encode(false, members);
    }

    public static Object encode(boolean compact, Map<?, ?> members) {

        if (compact) {
            JSONObject object = new JSONObject();

            for (Map.Entry<?, ?> member : members.entrySet()) {
                Object value = member.getValue();

                // 支持组合属性嵌套解析
                if (value instanceof Map<?, ?>) {
                    Map<?, ?> map = (Map<?, ?>) value;
                    value = encode(compact, map);
                }

                object.put("#" + member.getKey(), value);
            }

            return object;
        } else {
            JSONArray array = new JSONArray();

            for (Map.Entry<?, ?> member : members.entrySet()) {
                Object value = member.getValue();

                // 支持组合属性嵌套解析
                if (value instanceof Map<?, ?>) {
                    Map<?, ?> map = (Map<?, ?>) value;
                    value = encode(compact, map);
                }

                array.add(new JSONObject()
                        .fluentPut("piid", member.getKey())
                        .fluentPut("value", value)
                );
            }

            return array;
        }
    }
}
