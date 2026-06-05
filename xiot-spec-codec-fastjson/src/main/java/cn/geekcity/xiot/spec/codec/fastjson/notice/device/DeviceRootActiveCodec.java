package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.codec.fastjson.device.DeviceCodec;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceRootActive;

/**
 * @author ouyang
 */
public final class DeviceRootActiveCodec {

    private DeviceRootActiveCodec() {
    }

    public static JSONObject encode(DeviceRootActive x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("children", DeviceCodec.encode(x.children()));
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceRootActive decode(JSONObject o) {
        String did = FastJsonUtil.getStringWithDefault(o, "did", "");
        JSONArray array = o.getJSONArray("children");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new DeviceRootActive(timestamp, did).children(DeviceCodec.decode(array));
    }
}
