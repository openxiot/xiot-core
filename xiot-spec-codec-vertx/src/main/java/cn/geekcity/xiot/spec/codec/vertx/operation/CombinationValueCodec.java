package cn.geekcity.xiot.spec.codec.vertx.operation;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CombinationValueCodec {

    private CombinationValueCodec() {
    }

    public static Map<Integer, Object> decode(JsonArray array) {
        Map<Integer, Object> members = new HashMap<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                Object o = array.getValue(i);
                if (o instanceof JsonObject) {
                    Integer piid = ((JsonObject) o).getInteger("piid", 0);
                    Object value = ((JsonObject) o).getValue("value", null);

                    // piid和value都取不到，则此组合值无效，应该是一个属性值列表
                    if (piid == null || value == null) {
                        return null;
                    }

                    // 支持组合属性嵌套解析
                    if (value instanceof JsonArray) {
                        JsonArray jsonArray = (JsonArray) value;
                        value = decode(jsonArray);
                    } else if (value instanceof JsonObject) {
                        JsonObject jsonObject = (JsonObject) value;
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

    public static Map<Integer, Object> decode(JsonObject o) {
        Map<Integer, Object> members = new HashMap<>();

        // 组合属性嵌套这里解析出来的value类型是LinkedHashMap or ArrayList
        o.getMap().forEach((k, v) -> {
            String piid = k.substring(1);

            if (v instanceof Map<?, ?>) {
                Map<String, Object> map = (Map<String, Object>) v;
                JsonObject jsonObject = new JsonObject(map);
                v = decode(jsonObject);
            } else if (v instanceof List<?>) {
                List<?> list = (List<?>) v;
                JsonArray jsonArray = new JsonArray(list);
                v = decode(jsonArray);
            }

            members.put(Integer.parseInt(piid), v);
        });

        return members;
    }

    public static Object encode(Map<Integer, Object> members) {
        return encode(false, members);
    }

    public static Object encode(boolean compact, Map<?, ?> members) {
        if (compact) {
            JsonObject object = new JsonObject();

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
            JsonArray array = new JsonArray();

            for (Map.Entry<?, ?> member : members.entrySet()) {
                Object value = member.getValue();

                // 支持组合属性嵌套解析
                if (value instanceof Map<?, ?>) {
                    Map<?, ?> map = (Map<?, ?>) value;
                    value = encode(compact, map);
                }

                array.add(new JsonObject().put("piid", member.getKey()).put("value", value));
            }

            return array;
        }
    }
}
