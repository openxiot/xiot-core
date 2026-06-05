package cn.geekcity.xiot.spec.codec.generic.error;

import org.json.JSONObject;
import cn.geekcity.xiot.spec.error.IotError;

/**
 * IoTErrorCodec @author dst on 2020/10/21 14:42
 */
public final class IotErrorCodec {

    private IotErrorCodec() {
    }

    public static IotError decode(JSONObject o) {
        int status = o.optInt("status", 0);
        String description = o.optString("description", null);
        return new IotError(status, description);
    }

    public static JSONObject encode(IotError iotError) {
        return new JSONObject()
                .put("status", iotError.status())
                .put("description", iotError.description());
    }
}
