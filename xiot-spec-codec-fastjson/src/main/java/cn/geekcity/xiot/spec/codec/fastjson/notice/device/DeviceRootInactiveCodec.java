package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceRootInactive;

/**
 * @author ouyang
 */
public final class DeviceRootInactiveCodec {

    private DeviceRootInactiveCodec() {
    }

    public static JSONObject encode(DeviceRootInactive x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceRootInactive decode(JSONObject o) {
        String did = FastJsonUtil.getStringWithDefault(o, "did", "");
        Long timestamp = FastJsonUtil.getLongWithDefault(o, "timestamp", System.currentTimeMillis());
        return new DeviceRootInactive(timestamp, did);
    }
}
