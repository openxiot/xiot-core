package cn.geekcity.xiot.spec.codec.vertx.device;

import cn.geekcity.xiot.spec.codec.vertx.somewhere.SomewhereCodec;
import cn.geekcity.xiot.spec.codec.vertx.summary.SummaryCodec;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.where.Somewhere;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ouyang
 */
public class DeviceCodec {

    private DeviceCodec() {
    }

    public static List<Device> decode(JsonArray array) {
        List<Device> children = new ArrayList<>();

        if (array != null) {
            array.forEach(o -> {
                if (o instanceof JsonObject) {
                    children.add(decode((JsonObject) o));
                }
            });
        }

        return children;
    }

    public static Device decode(JsonObject o) {
        String did = o.getString("did", "");
        String token = o.getString("token", null);
        Summary summary = SummaryCodec.decode(o.getJsonObject("summary", null));
        Somewhere somewhere = SomewhereCodec.decode(o.getJsonObject("somewhere", null));
        return new Device(did, token, summary, somewhere);
    }

    public static JsonObject encode(Device device) {
        JsonObject o = new JsonObject().put("did", device.did());

        if (device.token() != null) {
            o.put("token", device.token());
        }

        if (device.summary() != null) {
            o.put("summary", SummaryCodec.encode(device.summary()));
        }

        if (device.somewhere() != null) {
            o.put("somewhere", SomewhereCodec.encode(device.somewhere()));
        }

        return o;
    }

    public static JsonArray encode(Collection<Device> list) {
        List<JsonObject> array = list.stream()
                .map(DeviceCodec::encode)
                .collect(Collectors.toList());
        return new JsonArray(array);
    }
}