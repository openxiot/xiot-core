package cn.geekcity.xiot.spec.codec.vertx.summary;

import cn.geekcity.xiot.spec.summary.Summary;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public class SummaryCodec {

    private SummaryCodec() {
    }

    public static List<Summary> decode(List<JsonObject> list) {
        return list.stream().map(SummaryCodec::decode).collect(Collectors.toList());
    }

    public static Summary decode(JsonObject object) {
        if (object == null) {
            return null;
        }

        String type = object.getString("type", "");
        boolean online = false;
        Object onlineValue = object.getValue("online", null);
        if (onlineValue != null) {
            if (onlineValue instanceof Integer) {
                online = ((Integer) onlineValue == 1);
            } else if (onlineValue instanceof Boolean) {
                online = (Boolean) onlineValue;
            }
        }

        String parentId = object.getString("parentId", null);
        String rootId = object.getString("rootId", null);
        List<String> members = fromArray(object.getJsonArray("members", null));
        String protocol = object.getString("protocol", null);
        String cloudId = object.getString("cloudId", null);
        long lastOnline = object.getLong("lastOnline", 0L);
        long lastOffline = object.getLong("lastOffline", 0L);

        Summary summary = new Summary()
                .type(type)
                .online(online)
                .parentId(parentId)
                .rootId(rootId)
                .members(members)
                .protocol(protocol)
                .cloudId(cloudId);

        if (lastOnline > 0) {
            summary.lastOnline(lastOnline);
        }

        if (lastOffline > 0) {
            summary.lastOffline(lastOffline);
        }

        return summary;
    }

    public static List<Summary> decode(JsonArray array) {
        List<Summary> list = new ArrayList<>();

        if (array != null) {
            list = array.stream()
                    .filter(x -> x instanceof JsonObject)
                    .map(x -> SummaryCodec.decode((JsonObject) x))
                    .collect(Collectors.toList());
        }

        return list;
    }

    public static JsonObject encode(Summary s) {
        JsonObject o = new JsonObject();

        if (s.type() != null) {
            o.put("type", s.type().toString());
        }

        if (s.online() != null) {
            o.put("online", s.online());
        }

        if (s.parentId() != null) {
            if (!s.parentId().isEmpty()) {
                o.put("parentId", s.parentId());
            }
        }

        if (s.rootId() != null) {
            if (!s.rootId().isEmpty()) {
                o.put("rootId", s.rootId());
            }
        }

        if (s.cloudId() != null) {
            o.put("cloudId", s.cloudId());
        }

        if (s.members() != null) {
            if (!s.members().isEmpty()) {
                o.put("members", toArray(s.members()));
            }
        }

        if (s.protocol() != null) {
            o.put("protocol", s.protocol());
        }

        if (s.lastOnline() != null) {
            o.put("lastOnline", s.lastOnlineTime());
        }

        if (s.lastOffline() != null) {
            o.put("lastOffline", s.lastOfflineTime());
        }

        return o;
    }

    public static JsonArray encode(Collection<Summary> list) {
        List<JsonObject> array = list.stream()
                .map(SummaryCodec::encode)
                .collect(Collectors.toList());
        return new JsonArray(array);
    }

    private static List<String> fromArray(JsonArray array) {
        List<String> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof String) {
                    list.add((String) o);
                }
            }
        }

        return list;
    }

    private static JsonArray toArray(List<String> list) {
        return new JsonArray(list);
    }
}