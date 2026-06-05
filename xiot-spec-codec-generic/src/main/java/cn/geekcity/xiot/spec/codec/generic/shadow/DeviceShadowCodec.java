package cn.geekcity.xiot.spec.codec.generic.shadow;

import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceShadowCodec {

    public static List<DeviceShadow> decode(JSONArray array) {
        List<DeviceShadow> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                JSONObject o = array.getJSONObject(i);
                list.add(decode(o));
            }
        }

        return list;
    }

    public static DeviceShadow decode(JSONObject o) {
        String did = o.getString("did");
        JSONArray array = o.getJSONArray("shadows");
        return new DeviceShadow(did, ShadowCodec.decode(array));
    }

    public static JSONArray encode(List<DeviceShadow> devices) {
        List<JSONObject> list = new ArrayList<>();

        for (DeviceShadow m : devices) {
            list.add(encode(m));
        }

        return new JSONArray(list);
    }

    public static JSONObject encode(DeviceShadow device) {
        return new JSONObject()
                .put("did", device.did())
                .put("shadows", ShadowCodec.encode(device.shadows()));
    }
}
