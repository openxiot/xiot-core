package cn.geekcity.xiot.spec.codec.vertx.history;

import cn.geekcity.xiot.spec.history.DeviceHistory;
import cn.geekcity.xiot.spec.history.EventHistory;
import cn.geekcity.xiot.spec.history.PropertyHistory;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@link DeviceHistory} 的 JSON 编解码 —— 形状对齐 DeviceShadowCodec（静态方法、
 * 字符串键），是历史读取链路（event → controlpoint → manipulation → matrix）的统一响应体：
 *
 * <pre>
 * {"did": "...",
 *  "properties": [{"timestamp": 1, "pid": "did.siid.piid", "value": ...}],
 *  "events": [{"timestamp": 1, "eid": "did.siid.eiid", "oid": "...",
 *              "arguments": {"1": [...]}}]}
 * </pre>
 *
 * round-trip 口径（保证 decode→encode 与原文逐字相等）：
 * <ul>
 *   <li>{@code properties}/{@code events} 恒写数组（null 写成空数组），decode 缺键得空表；</li>
 *   <li>{@code arguments} 为 null 不写键（Integer 键在 JSON 里是字符串键，编解码互转）；</li>
 *   <li>{@code timestamp}/{@code eid}/{@code oid}/{@code pid} 为 null 不写键；</li>
 *   <li>{@code value} 原样透传（对象/数组/标量原进原出）。</li>
 * </ul>
 *
 * @author ouyang
 */
public final class DeviceHistoryCodec {

    private DeviceHistoryCodec() {
    }

    public static List<DeviceHistory> decode(JsonArray array) {
        List<DeviceHistory> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                list.add(decode(array.getJsonObject(i)));
            }
        }

        return list;
    }

    public static DeviceHistory decode(JsonObject o) {
        String did = o.getString("did");

        List<PropertyHistory> properties = new ArrayList<>();
        JsonArray propertiesArray = o.getJsonArray("properties");
        if (propertiesArray != null) {
            for (int i = 0; i < propertiesArray.size(); ++i) {
                properties.add(decodeProperty(propertiesArray.getJsonObject(i)));
            }
        }

        List<EventHistory> events = new ArrayList<>();
        JsonArray eventsArray = o.getJsonArray("events");
        if (eventsArray != null) {
            for (int i = 0; i < eventsArray.size(); ++i) {
                events.add(decodeEvent(eventsArray.getJsonObject(i)));
            }
        }

        return new DeviceHistory(did, properties, events);
    }

    public static JsonArray encode(List<DeviceHistory> histories) {
        List<JsonObject> list = new ArrayList<>();

        for (DeviceHistory m : histories) {
            list.add(encode(m));
        }

        return new JsonArray(list);
    }

    public static JsonObject encode(DeviceHistory history) {
        JsonArray properties = new JsonArray();
        if (history.properties() != null) {
            for (PropertyHistory p : history.properties()) {
                properties.add(encodeProperty(p));
            }
        }

        JsonArray events = new JsonArray();
        if (history.events() != null) {
            for (EventHistory e : history.events()) {
                events.add(encodeEvent(e));
            }
        }

        return new JsonObject()
                .put("did", history.did())
                .put("properties", properties)
                .put("events", events);
    }

    private static PropertyHistory decodeProperty(JsonObject o) {
        return new PropertyHistory(o.getLong("timestamp"), o.getString("pid"), o.getValue("value"));
    }

    private static JsonObject encodeProperty(PropertyHistory p) {
        JsonObject o = new JsonObject().put("value", p.value());
        if (p.timestamp() != null) {
            o.put("timestamp", p.timestamp());
        }
        if (p.pid() != null) {
            o.put("pid", p.pid());
        }
        return o;
    }

    private static EventHistory decodeEvent(JsonObject o) {
        Map<Integer, List<Object>> arguments = null;
        JsonObject argumentsObject = o.getJsonObject("arguments");
        if (argumentsObject != null) {
            arguments = new HashMap<>();
            for (String key : argumentsObject.fieldNames()) {
                JsonArray array = argumentsObject.getJsonArray(key);
                arguments.put(Integer.parseInt(key), array != null ? array.getList() : null);
            }
        }

        return new EventHistory(o.getLong("timestamp"), o.getString("eid"), o.getString("oid"), arguments);
    }

    private static JsonObject encodeEvent(EventHistory e) {
        JsonObject o = new JsonObject();
        if (e.timestamp() != null) {
            o.put("timestamp", e.timestamp());
        }
        if (e.eid() != null) {
            o.put("eid", e.eid());
        }
        if (e.oid() != null) {
            o.put("oid", e.oid());
        }
        if (e.arguments() != null) {
            JsonObject arguments = new JsonObject();
            for (Map.Entry<Integer, List<Object>> entry : e.arguments().entrySet()) {
                List<Object> values = entry.getValue();
                arguments.put(String.valueOf(entry.getKey()), values != null ? new JsonArray(values) : null);
            }
            o.put("arguments", arguments);
        }
        return o;
    }
}
