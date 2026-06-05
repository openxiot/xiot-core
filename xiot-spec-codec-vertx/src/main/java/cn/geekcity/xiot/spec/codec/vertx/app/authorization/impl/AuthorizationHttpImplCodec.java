package cn.geekcity.xiot.spec.codec.vertx.app.authorization.impl;

import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationHttpImpl;
import io.vertx.core.json.JsonObject;

public class AuthorizationHttpImplCodec {

    public static AuthorizationHttpImpl decode(JsonObject o) {
        return new AuthorizationHttpImpl(o.getString("url", null));
    }

    public static JsonObject encode(AuthorizationHttpImpl e) {
        return new JsonObject().put("url", e.url());
    }
}
