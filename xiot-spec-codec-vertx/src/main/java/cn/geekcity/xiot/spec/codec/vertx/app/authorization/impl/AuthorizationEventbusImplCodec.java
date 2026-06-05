package cn.geekcity.xiot.spec.codec.vertx.app.authorization.impl;

import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationEventbusImpl;
import io.vertx.core.json.JsonObject;

public class AuthorizationEventbusImplCodec {

    public static AuthorizationEventbusImpl decode(JsonObject o) {
        return new AuthorizationEventbusImpl(o.getString("address", null));
    }

    public static JsonObject encode(AuthorizationEventbusImpl e) {
        return new JsonObject().put("address", e.address());
    }
}
