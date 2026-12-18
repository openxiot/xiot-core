package cn.geekcity.xiot.spec.codec.vertx.history;

import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.history.DeviceChangedHistory;
import cn.geekcity.xiot.spec.history.EventOccurredHistory;
import cn.geekcity.xiot.spec.history.PropertyChangedHistory;
import cn.geekcity.xiot.spec.history.SummaryChangedHistory;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@link DeviceChangedHistory} 的 JSON 编解码 —— 形状对齐 DeviceShadowCodec（静态方法、
 * 字符串键），是历史读取链路（event → controlpoint → manipulation → matrix）的统一响应体：
 *
 * <pre>
 * {"did": "...",
 *  "properties": [{"timestamp": 1, "pid": "did.siid.piid", "value": ...}],
 *  "events": [{"timestamp": 1, "eid": "did.siid.eiid", "oid": "...",
 *              "arguments": {"1": [...]}}],
 *  "summaries": [{"timestamp": 1, "summary": {"type": "...", "online": true, ...}}]}
 * </pre>
 *
 * round-trip 口径（保证 decode→encode 与原文逐字相等）：
 * <ul>
 *   <li>{@code properties}/{@code events}/{@code summaries} 恒写数组（null 写成空数组），
 *       decode 缺键得空表；</li>
 *   <li>{@code summary} 快照的字段取舍按 {@link SummaryCodec} 既有口径（null 不写键）；</li>
 *   <li>{@code arguments} 为 null 不写键（Integer 键在 JSON 里是字符串键，编解码互转）；</li>
 *   <li>{@code timestamp}/{@code eid}/{@code oid}/{@code pid} 为 null 不写键；</li>
 *   <li>{@code value} 原样透传（对象/数组/标量原进原出）。</li>
 * </ul>
 *
 * @author ouyang
 */
public final class DeviceChangedHistoryCodec {

    private DeviceChangedHistoryCodec() {
    }

    public static List<DeviceChangedHistory> decode(JsonArray array) {
        List<DeviceChangedHistory> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                list.add(decode(array.getJsonObject(i)));
            }
        }

        return list;
    }

    public static DeviceChangedHistory decode(JsonObject o) {
        String did = o.getString("did");

        List<PropertyChangedHistory> properties = new ArrayList<>();
        JsonArray propertiesArray = o.getJsonArray("properties");
        if (propertiesArray != null) {
            for (int i = 0; i < propertiesArray.size(); ++i) {
                properties.add(decodeProperty(propertiesArray.getJsonObject(i)));
            }
        }

        List<EventOccurredHistory> events = new ArrayList<>();
        JsonArray eventsArray = o.getJsonArray("events");
        if (eventsArray != null) {
            for (int i = 0; i < eventsArray.size(); ++i) {
                events.add(decodeEvent(eventsArray.getJsonObject(i)));
            }
        }

        List<SummaryChangedHistory> summaries = new ArrayList<>();
        JsonArray summariesArray = o.getJsonArray("summaries");
        if (summariesArray != null) {
            for (int i = 0; i < summariesArray.size(); ++i) {
                summaries.add(decodeSummary(summariesArray.getJsonObject(i)));
            }
        }

        return new DeviceChangedHistory(did, properties, events).summaries(summaries);
    }

    public static JsonArray encode(List<DeviceChangedHistory> histories) {
        List<JsonObject> list = new ArrayList<>();

        for (DeviceChangedHistory m : histories) {
            list.add(encode(m));
        }

        return new JsonArray(list);
    }

    public static JsonObject encode(DeviceChangedHistory history) {
        JsonArray properties = new JsonArray();
        if (history.properties() != null) {
            for (PropertyChangedHistory p : history.properties()) {
                properties.add(encodeProperty(p));
            }
        }

        JsonArray events = new JsonArray();
        if (history.events() != null) {
            for (EventOccurredHistory e : history.events()) {
                events.add(encodeEvent(e));
            }
        }

        JsonArray summaries = new JsonArray();
        if (history.summaries() != null) {
            for (SummaryChangedHistory s : history.summaries()) {
                summaries.add(encodeSummary(s));
            }
        }

        return new JsonObject()
                .put("did", history.did())
                .put("properties", properties)
                .put("events", events)
                .put("summaries", summaries);
    }

    private static PropertyChangedHistory decodeProperty(JsonObject o) {
        return new PropertyChangedHistory(o.getLong("timestamp"), o.getString("pid"), o.getValue("value"));
    }

    private static JsonObject encodeProperty(PropertyChangedHistory p) {
        JsonObject o = new JsonObject().put("value", p.value());
        if (p.timestamp() != null) {
            o.put("timestamp", p.timestamp());
        }
        if (p.pid() != null) {
            o.put("pid", p.pid());
        }
        return o;
    }

    private static EventOccurredHistory decodeEvent(JsonObject o) {
        Map<Integer, List<Object>> arguments = null;
        JsonObject argumentsObject = o.getJsonObject("arguments");
        if (argumentsObject != null) {
            arguments = new HashMap<>();
            for (String key : argumentsObject.fieldNames()) {
                JsonArray array = argumentsObject.getJsonArray(key);
                arguments.put(Integer.parseInt(key), array != null ? array.getList() : null);
            }
        }

        return new EventOccurredHistory(o.getLong("timestamp"), o.getString("eid"), o.getString("oid"), arguments);
    }

    private static JsonObject encodeEvent(EventOccurredHistory e) {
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

    private static SummaryChangedHistory decodeSummary(JsonObject o) {
        return new SummaryChangedHistory(o.getLong("timestamp"), SummaryCodec.decode(o.getJsonObject("summary")));
    }

    private static JsonObject encodeSummary(SummaryChangedHistory s) {
        JsonObject o = new JsonObject();
        if (s.timestamp() != null) {
            o.put("timestamp", s.timestamp());
        }
        if (s.summary() != null) {
            o.put("summary", SummaryCodec.encode(s.summary()));
        }
        return o;
    }
}
