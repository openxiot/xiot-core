package cn.geekcity.xiot.spec.codec.generic.device;

import cn.geekcity.xiot.spec.codec.generic.somewhere.SomewhereCodec;
import cn.geekcity.xiot.spec.codec.generic.summary.SummaryCodec;
import cn.geekcity.xiot.spec.device.Device;
import cn.geekcity.xiot.spec.summary.Summary;
import cn.geekcity.xiot.spec.where.Somewhere;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author ouyang
 */
public class DeviceCodec {

    private DeviceCodec() {
    }

    public static List<Device> decode(JSONArray array) {
        List<Device> children = new ArrayList<>();

        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.optJSONObject(i);
                if (o != null) {
                    children.add(decode(o));
                }
            }
        }

        return children;
    }

    public static Device decode(JSONObject o) {
        String did = o.optString("did", "");
        String token = o.optString("token", null);
        Summary summary = SummaryCodec.decode(o.optJSONObject("summary", null));
        Somewhere somewhere = SomewhereCodec.decode(o.optJSONObject("somewhere", null));
        return new Device(did, token, summary, somewhere);
    }

    public static JSONObject encode(Device device) {
        JSONObject o = new JSONObject().put("did", device.did());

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

    public static JSONArray encode(Collection<Device> list) {
        List<JSONObject> array = new ArrayList<>();

        for (Device device : list) {
            array.add(encode(device));
        }

        return new JSONArray(array);
    }
}