package cn.geekcity.xiot.spec.codec.vertx.ownership;

import cn.geekcity.xiot.spec.ownership.DeviceOwner;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class DeviceOwnerCodec {

    private DeviceOwnerCodec() {
    }

    public static List<DeviceOwner> decode(JsonArray array) {
        List<DeviceOwner> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<DeviceOwner> ownerships) {
        return new JsonArray(ownerships.stream().map(DeviceOwnerCodec::encode).collect(Collectors.toList()));
    }

    public static DeviceOwner decode(JsonObject o) {
        return new DeviceOwner(
                o.getString("appId"),
                o.getString("ownerId")
        );
    }

    public static JsonObject encode(DeviceOwner o) {
        return new JsonObject()
                .put("appId", o.appId())
                .put("ownerId", o.ownerId());
    }
}
