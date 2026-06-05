package cn.geekcity.xiot.spec.codec.generic.summary;

import cn.geekcity.xiot.spec.summary.Summary;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ouyang
 */
public class SummaryCodec {

    private SummaryCodec() {
    }

    public static List<Summary> decode(List<JSONObject> list) {
        List<Summary> devices = new ArrayList<>();

        if (list != null) {
            for (JSONObject object : list) {
                devices.add(SummaryCodec.decode(object));
            }
        }

        return devices;
    }

    public static Summary decode(JSONObject object) {
        if (object == null) {
            return null;
        }

        String type = object.optString("type", "");

        boolean online = false;
        Object onlineValue = object.opt("online");
        if (onlineValue != null) {
            if (onlineValue instanceof Integer) {
                online = ((Integer) onlineValue == 1);
            } else if (onlineValue instanceof Boolean) {
                online = (Boolean) onlineValue;
            }
        }

        String parentId = object.optString("parentId", null);
        String rootId = object.optString("rootId", null);
        List<String> members = fromArray(object.optJSONArray("members"));
        String protocol = object.optString("protocol", null);
        String cloudId = object.optString("cloudId", null);
        long lastOnline = object.optLong("lastOnline", 0L);
        long lastOffline = object.optLong("lastOffline", 0L);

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

    private static List<String> fromArray(JSONArray array) {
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

    private static JSONArray toArray(List<String> list) {
        return new JSONArray(list);
    }

    public static List<Summary> decode(JSONArray array) {
        List<Summary> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                list.add(decode(array.getJSONObject(i)));
            }
        }

        return list;
    }

    public static JSONObject encode(Summary s) {
        JSONObject o = new JSONObject();

        if (s.type() != null) {
            o.put("type", s.type().toString());
        }

        if (s.online() != null) {
            o.put("online", s.online());
        }

        if (s.parentId() != null) {
            o.put("parentId", s.parentId());
        }

        if (s.rootId() != null) {
            o.put("rootId", s.rootId());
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

    public static JSONArray encode(List<Summary> list) {
        JSONArray array = new JSONArray();

        for (Summary s : list) {
            array.put(encode(s));
        }

        return array;
    }
}