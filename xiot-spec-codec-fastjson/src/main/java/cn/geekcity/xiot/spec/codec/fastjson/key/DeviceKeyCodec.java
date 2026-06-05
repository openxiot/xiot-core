package cn.geekcity.xiot.spec.codec.fastjson.key;

import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.key.DeviceKey;
import com.alibaba.fastjson.JSONObject;

public final class DeviceKeyCodec {

    private DeviceKeyCodec() {
    }

    public static JSONObject encode(DeviceKey device) {
        return new JSONObject()
                .fluentPut("did", device.did())
                .fluentPut("ltsk", device.ltsk())
                .fluentPut("ltpk", device.ltpk())
                .fluentPut("seed", device.seed())
                .fluentPut("productId", device.productId());
    }

    public static DeviceKey decode(JSONObject o) {
        return new DeviceKey(
                FastJsonUtil.getStringWithDefault(o, "did", ""),
                FastJsonUtil.getStringWithDefault(o, "ltpk", ""),
                FastJsonUtil.getStringWithDefault(o, "ltsk", ""),
                FastJsonUtil.getStringWithDefault(o, "seed", ""),
                FastJsonUtil.getStringWithDefault(o, "productId", "")
        );
    }
}
