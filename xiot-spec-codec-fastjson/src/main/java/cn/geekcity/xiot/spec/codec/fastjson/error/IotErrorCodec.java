package cn.geekcity.xiot.spec.codec.fastjson.error;

import com.alibaba.fastjson.JSONObject;
import cn.geekcity.xiot.spec.codec.fastjson.util.FastJsonUtil;
import cn.geekcity.xiot.spec.error.IotError;

/**
 * IoTErrorCodec @author dst on 2020/10/21 14:42
 */
public final class IotErrorCodec {

    private IotErrorCodec() {
    }

    public static IotError decode(JSONObject o) {
        int status = FastJsonUtil.getIntWithDefault(o, "status", 0);
        String description = FastJsonUtil.getStringWithDefault(o, "description", null);
        return new IotError(status, description);
    }

    public static JSONObject encode(IotError iotError) {
        return new JSONObject()
                .fluentPut("status", iotError.status())
                .fluentPut("description", iotError.description());
    }
}
