package cn.geekcity.xiot.spec.codec.generic.ownership;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceOwnerCodec {

    private DeviceOwnerCodec() {
    }

    public static List<DeviceOwner> decode(JSONArray array) {
        List<DeviceOwner> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    list.add(decode((JSONObject) o));
                }
            }
        }

        return list;
    }

    public static JSONArray encode(List<DeviceOwner> ownerships) {
        JSONArray array = new JSONArray();

        for (DeviceOwner ownership : ownerships) {
            array.put(encode(ownership));
        }

        return array;
    }

    public static DeviceOwner decode(JSONObject o) {
        return new DeviceOwner(
                o.getString("appId"),
                o.getString("ownerId")
        );
    }

    public static JSONObject encode(DeviceOwner o) {
        return new JSONObject()
                .put("appId", o.appId())
                .put("ownerId", o.ownerId());
    }
}
