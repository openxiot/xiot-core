package cn.geekcity.xiot.spec.codec.generic.app.authorization;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationHttpImpl;
import org.json.JSONObject;

public class AuthorizationHttpImplCodec {
    public static Authorization decode(JSONObject o) {
        return new AuthorizationHttpImpl(o.optString("url", null));
    }

    public static JSONObject encode(AuthorizationHttpImpl e) {
        return new JSONObject().put("url", e.url());
    }
}
