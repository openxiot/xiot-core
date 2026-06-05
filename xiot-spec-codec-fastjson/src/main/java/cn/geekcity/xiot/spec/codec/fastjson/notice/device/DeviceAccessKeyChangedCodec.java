package cn.geekcity.xiot.spec.codec.fastjson.notice.device;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.notice.device.impl.DeviceAccessKeyChanged;

/**
 * @author ouyang
 */
public final class DeviceAccessKeyChangedCodec {

    private DeviceAccessKeyChangedCodec() {
    }

    public static JSONObject encode(DeviceAccessKeyChanged x) {
        JSONObject o = new JSONObject();
        o.put("did", x.did());
        o.put("key", x.key());
        o.put("timestamp", x.timestamp());
        return o;
    }

    public static DeviceAccessKeyChanged decode(JSONObject object) {
        String did = FastJsonUtil.getStringWithDefault(object, "did", "");
        String key = FastJsonUtil.getStringWithDefault(object, "key", "");
        Long timestamp = FastJsonUtil.getLongWithDefault(object, "timestamp", System.currentTimeMillis());
        return new DeviceAccessKeyChanged(timestamp, did, key);
    }
}
