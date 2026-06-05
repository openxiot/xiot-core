package cn.geekcity.xiot.spec.codec.vertx.registry;

import cn.geekcity.xiot.spec.codec.vertx.registry.accesspoint.AccessPointCodec;
import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.registry.DeviceRegistry;
import cn.geekcity.xiot.spec.registry.accesspoint.AccessPoint;
import cn.geekcity.xiot.spec.summary.Summary;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class DeviceRegistryCodec {

    private DeviceRegistryCodec() {
    }

    public static DeviceRegistry decode(JsonObject o) {
        String did = o.getString("did", "");
        Summary summary = SummaryCodec.decode(o.getJsonObject("summary", null));
        String accessKey = o.getString("accessKey", "");
        String accessProtocol = o.getString("accessProtocol", "");
        AccessPoint accessPoint = AccessPointCodec.decode(o.getJsonObject("accessPoint", new JsonObject()));
        return new DeviceRegistry(did, summary, accessKey, accessPoint, accessProtocol);
    }

    public static JsonObject encode(DeviceRegistry registry) {
        JsonObject o = new JsonObject()
                .put("did", registry.did())
                .put("accessKey", registry.accessKey())
                .put("accessPoint", AccessPointCodec.encode(registry.accessPoint()))
                .put("accessProtocol", registry.accessProtocol())
                ;

        if (registry.summary() != null) {
            o.put("summary", SummaryCodec.encode(registry.summary()));
        }

        return o;
    }

    public static List<DeviceRegistry> decode(JsonArray array) {
        List<DeviceRegistry> list = new ArrayList<>();

        if (array != null) {
            for (Object o : array) {
                if (o instanceof JsonObject) {
                    list.add(decode((JsonObject) o));
                }
            }
        }

        return list;
    }

    public static JsonArray encode(List<DeviceRegistry> array) {
        List<JsonObject> list = new ArrayList<>();

        if (array != null) {
            for (DeviceRegistry o : array) {
                list.add(encode(o));
            }
        }

        return new JsonArray(list);
    }
}
