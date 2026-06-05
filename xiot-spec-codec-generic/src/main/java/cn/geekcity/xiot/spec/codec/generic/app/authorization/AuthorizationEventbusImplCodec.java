package cn.geekcity.xiot.spec.codec.generic.app.authorization;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationEventbusImpl;
import org.json.JSONObject;

public class AuthorizationEventbusImplCodec {

    public static Authorization decode(JSONObject o) {
        return new AuthorizationEventbusImpl(o.optString("address", null));
    }

    public static JSONObject encode(AuthorizationEventbusImpl e) {
        return new JSONObject().put("address", e.address());
    }
}
