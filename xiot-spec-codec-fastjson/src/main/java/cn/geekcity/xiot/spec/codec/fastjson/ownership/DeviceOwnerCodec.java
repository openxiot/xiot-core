package cn.geekcity.xiot.spec.codec.fastjson.ownership;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class DeviceOwnerCodec {

    private DeviceOwnerCodec() {
    }

    public static List<DeviceOwner> decode(JSONArray array) {
        List<DeviceOwner> list = new ArrayList<>();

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

    public static JSONArray encode(List<DeviceOwner> ownerships) {
        return new JSONArray(ownerships.stream().map(DeviceOwnerCodec::encode).collect(Collectors.toList()));
    }

    public static DeviceOwner decode(JSONObject o) {
        return new DeviceOwner(
                o.getString("appId"),
                o.getString("ownerId")
        );
    }

    public static JSONObject encode(DeviceOwner o) {
        return new JSONObject()
                .fluentPut("appId", o.appId())
                .fluentPut("ownerId", o.ownerId());
    }
}
