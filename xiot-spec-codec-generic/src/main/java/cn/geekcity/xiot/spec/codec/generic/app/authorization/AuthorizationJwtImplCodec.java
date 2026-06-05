package cn.geekcity.xiot.spec.codec.generic.app.authorization;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationJwtImpl;
import cn.geekcity.xiot.spec.codec.generic.jwt.JwtCodec;
import org.json.JSONObject;

public class AuthorizationJwtImplCodec {
    public static Authorization decode(JSONObject o) {
        return new AuthorizationJwtImpl(
                JwtCodec.decode(o)
        );
    }

    public static JSONObject encode(AuthorizationJwtImpl e) {
        return JwtCodec.encode(e.jwt());
    }
}
