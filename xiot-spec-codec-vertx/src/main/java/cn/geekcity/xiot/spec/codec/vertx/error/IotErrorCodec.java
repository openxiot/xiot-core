package cn.geekcity.xiot.spec.codec.vertx.error;

import cn.geekcity.xiot.spec.error.IotError;
import io.vertx.core.json.JsonObject;

/**
 * IoTError @author dst on 2020/10/21 14:49
 */
public final class IotErrorCodec {

    private IotErrorCodec() {
    }

    public static IotError decode(JsonObject o) {
        int status = o.getInteger("status", 0);
        String description = o.getString("description", null);
        return new IotError(status, description);
    }

    public static JsonObject encode(IotError iotError) {
        return new JsonObject()
                .put("status", iotError.status())
                .put("description", iotError.description());
    }
}
