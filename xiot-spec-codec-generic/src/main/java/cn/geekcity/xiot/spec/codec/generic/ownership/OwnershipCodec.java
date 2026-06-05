package cn.geekcity.xiot.spec.codec.generic.ownership;

import cn.geekcity.xiot.spec.ownership.Ownership;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class OwnershipCodec {

    private OwnershipCodec() {
    }

    public static List<Ownership> decode(JSONArray array) {
        List<Ownership> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<Ownership> ownerships) {
        JSONArray array = new JSONArray();

        for (Ownership ownership : ownerships) {
            array.put(encode(ownership));
        }

        return array;
    }

    public static Ownership decode(JSONObject o) {
        Ownership ownership = new Ownership(
                o.getString("appId"),
                o.getString("ownerId"),
                o.getString("did"),
                o.getString("token"),
                o.optString("rootId", null),
                o.optString("cloudId", null)
        );

        ownership.createAt(o.optLong("createAt", 0L));
        ownership.updateAt(o.optLong("updateAt", 0L));

        return ownership;
    }

    public static JSONObject encode(Ownership o) {
        JSONObject object = new JSONObject()
                .put("appId", o.appId())
                .put("ownerId", o.ownerId())
                .put("did", o.did())
                .put("token", o.token());

        if (o.rootId() != null) {
            object.put("rootId", o.rootId());
        }

        if (o.cloudId() != null) {
            object.put("cloudId", o.cloudId());
        }

        if (o.createAt() != null) {
            object.put("createAt", o.createAtTime());
        }

        if (o.updateAt() != null) {
            object.put("updateAt", o.updateAtTime());
        }

        return object;
    }
}
