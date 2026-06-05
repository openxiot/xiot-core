package cn.geekcity.xiot.spec.codec.fastjson.device;

import cn.geekcity.xiot.spec.codec.fastjson.summary.SummaryCodec;
import cn.geekcity.xiot.spec.device.Device;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.summary.Summary;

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
            for (int i = 0; i < array.size(); i++) {
                JSONObject o = array.getJSONObject(i);
                if (o != null) {
                    children.add(decode(o));
                }
            }
        }

        return children;
    }

    public static Device decode(JSONObject o) {
        String did = FastJsonUtil.getStringWithDefault(o, "did", "");
        Summary summary = SummaryCodec.decode(o.getJSONObject("summary"));
        return new Device(did).summary(summary).token(FastJsonUtil.getStringWithDefault(o, "token", null));
    }

    public static JSONObject encode(Device child) {
        JSONObject o = new JSONObject().fluentPut("did", child.did());

        if (child.summary() != null) {
            o.put("summary", SummaryCodec.encode(child.summary()));
        }

        if (child.token() != null) {
            o.put("token", child.token());
        }

        return o;
    }

    public static JSONArray encode(Collection<Device> list) {
        JSONArray array = new JSONArray();

        for (Device device : list) {
            array.add(encode(device));
        }

        return new JSONArray(array);
    }
}