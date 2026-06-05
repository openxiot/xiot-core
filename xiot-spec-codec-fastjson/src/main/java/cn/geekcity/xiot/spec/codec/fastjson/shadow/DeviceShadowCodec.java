package cn.geekcity.xiot.spec.codec.fastjson.shadow;

import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceShadowCodec {

    public static List<DeviceShadow> decode(JSONArray array) {
        List<DeviceShadow> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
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

        return new JSONArray().fluentAddAll(list);
    }

    public static JSONObject encode(DeviceShadow device) {
        return new JSONObject()
                .fluentPut("did", device.did())
                .fluentPut("shadows", ShadowCodec.encode(device.shadows()));
    }
}
