package cn.geekcity.xiot.spec.codec.vertx.shadow;

import cn.geekcity.xiot.spec.shadow.DeviceShadow;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceShadowCodec {

    public static List<DeviceShadow> decode(JsonArray array) {
        List<DeviceShadow> list = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.size(); ++i) {
                JsonObject o = array.getJsonObject(i);
                list.add(decode(o));
            }
        }

        return list;
    }

    public static DeviceShadow decode(JsonObject o) {
        String did = o.getString("did");
        JsonArray array = o.getJsonArray("shadows");
        return new DeviceShadow(did, ShadowCodec.decode(array));
    }

    public static JsonArray encode(List<DeviceShadow> devices) {
        List<JsonObject> list = new ArrayList<>();

        for (DeviceShadow m : devices) {
            list.add(encode(m));
        }

        return new JsonArray(list);
    }

    public static JsonObject encode(DeviceShadow device) {
        return new JsonObject()
                .put("did", device.did())
                .put("shadows", ShadowCodec.encode(device.shadows()));
    }
}
