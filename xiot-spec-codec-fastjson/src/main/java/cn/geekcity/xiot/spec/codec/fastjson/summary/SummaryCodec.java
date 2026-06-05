package cn.geekcity.xiot.spec.codec.fastjson.summary;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.where.Where;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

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

        String type = FastJsonUtil.getStringWithDefault(object, "type", "");

        boolean online = false;
        Object onlineValue = object.get("online");
        if (onlineValue != null) {
            if (onlineValue instanceof Integer) {
                online = ((Integer) onlineValue == 1);
            } else if (onlineValue instanceof Boolean) {
                online = (Boolean) onlineValue;
            }
        }

        String parentId = FastJsonUtil.getStringWithDefault(object, "parentId", null);
        String rootId = FastJsonUtil.getStringWithDefault(object, "rootId", null);
        List<String> members = fromArray(object.getJSONArray("members"));
        String protocol = FastJsonUtil.getStringWithDefault(object, "protocol", null);
        String cloudId = FastJsonUtil.getStringWithDefault(object, "cloudId", null);
        String where = FastJsonUtil.getStringWithDefault(object, "where", null);
        long lastOnline = FastJsonUtil.getLongWithDefault(object, "lastOnline", 0L);
        long lastOffline = FastJsonUtil.getLongWithDefault(object, "lastOffline", 0L);

        return new Summary(Where.of(where))
                .type(type)
                .online(online)
                .parentId(parentId)
                .rootId(rootId)
                .members(members)
                .protocol(protocol)
                .cloudId(cloudId)
                .lastOnline(lastOnline)
                .lastOffline(lastOffline)
                ;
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
        JSONArray array = new JSONArray();
        array.addAll(list);
        return array;
    }

    public static List<Summary> decode(JSONArray array) {
        List<Summary> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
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
            o.put("rootId", s.parentId());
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

        if (s.where() != null) {
            o.put("where", s.where().toString());
        }

        if (s.lastOnlineTime() != 0) {
            o.put("lastOnline", s.lastOnlineTime());
        }

        if (s.lastOfflineTime() != 0) {
            o.put("lastOffline", s.lastOfflineTime());
        }

        return o;
    }

    public static JSONArray encode(List<Summary> list) {
        JSONArray array = new JSONArray();

        for (Summary s : list) {
            array.add(encode(s));
        }

        return array;
    }
}