package cn.geekcity.xiot.spec.codec.vertx.app.authorization.impl;

import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationJwtImpl;
import cn.geekcity.xiot.spec.codec.vertx.jwt.JwtCodec;
import io.vertx.core.json.JsonObject;

public class AuthorizationJwtImplCodec {

    public static AuthorizationJwtImpl decode(JsonObject o) {
        return new AuthorizationJwtImpl(
                JwtCodec.decode(o)
        );
    }

    public static JsonObject encode(AuthorizationJwtImpl e) {
        return JwtCodec.encode(e.jwt());
    }
}
