package cn.geekcity.xiot.spec.codec.fastjson.app.authorization;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationJwtImpl;
import cn.geekcity.xiot.spec.codec.fastjson.jwt.JwtCodec;
import com.alibaba.fastjson.JSONObject;

public class AuthorizationJwtImplCodec {
    public static Authorization decode(JSONObject o) {
        return new AuthorizationJwtImpl(JwtCodec.decode(o));
    }

    public static JSONObject encode(AuthorizationJwtImpl e) {
        return JwtCodec.encode(e.jwt());
    }
}
