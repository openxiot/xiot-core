package cn.geekcity.xiot.spec.codec.fastjson.ownership;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.ownership.Ownership;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class OwnershipCodec {

    private OwnershipCodec() {
    }

    public static List<Ownership> decode(JSONArray array) {
        List<Ownership> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                JSONObject item;
                if (o instanceof JSONObject) {
                    item = (JSONObject) o;
                } else {
                    item = (JSONObject) JSONObject.toJSON(o);
                }
                list.add(decode(item));
            }
        }

        return list;
    }

    public static JSONArray encode(List<Ownership> ownerships) {
        return new JSONArray(ownerships.stream().map(OwnershipCodec::encode).collect(Collectors.toList()));
    }

    public static Ownership decode(JSONObject o) {
        Ownership ownership = new Ownership(
                o.getString("appId"),
                o.getString("ownerId"),
                o.getString("did"),
                o.getString("token"),
                FastJsonUtil.getStringWithDefault(o, "rootId", null),
                FastJsonUtil.getStringWithDefault(o, "cloudId", null)
        );

        ownership.createAt(FastJsonUtil.getLongWithDefault(o, "createAt", null));
        return ownership;
    }

    public static JSONObject encode(Ownership o) {
        JSONObject object = new JSONObject()
                .fluentPut("appId", o.appId())
                .fluentPut("ownerId", o.ownerId())
                .fluentPut("did", o.did())
                .fluentPut("cloudId", o.cloudId())
                .fluentPut("token", o.token());


        if (o.rootId() != null) {
            object.put("rootId", o.rootId());
        }

        if (o.cloudId() != null) {
            object.put("cloudId", o.cloudId());
        }

        if (o.createAt() != null) {
            object.put("createAt", o.createAt());
        }

        return object;
    }
}
