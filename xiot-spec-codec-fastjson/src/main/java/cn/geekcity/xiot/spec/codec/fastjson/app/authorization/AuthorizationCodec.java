package cn.geekcity.xiot.spec.codec.fastjson.app.authorization;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationEventbusImpl;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationHttpImpl;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationJwtImpl;
import com.alibaba.fastjson.JSONObject;

public class AuthorizationCodec {

    public static Authorization decode(JSONObject o) {
        String type = o.getString("type");

        switch (type) {
            case "eventbus":
                return AuthorizationEventbusImplCodec.decode(o.getJSONObject("eventbus"));

            case "http":
                return AuthorizationHttpImplCodec.decode(o.getJSONObject("http"));

            case "jwt":
                return AuthorizationJwtImplCodec.decode(o.getJSONObject("jwt"));

            default:
                throw new IllegalArgumentException("Authentication Invalid: " + o);
        }
    }

    public static JSONObject encode(Authorization a) {
        JSONObject o = new JSONObject();
        o.put("type", a.type().toString());

        if (a instanceof AuthorizationEventbusImpl) {
            AuthorizationEventbusImpl e = (AuthorizationEventbusImpl) a;
            o.put("eventbus", AuthorizationEventbusImplCodec.encode(e));
        } else if (a instanceof AuthorizationHttpImpl) {
            AuthorizationHttpImpl e = (AuthorizationHttpImpl) a;
            o.put("http", AuthorizationHttpImplCodec.encode(e));
        } else if (a instanceof AuthorizationJwtImpl) {
            AuthorizationJwtImpl e = (AuthorizationJwtImpl) a;
            o.put("jwt", AuthorizationJwtImplCodec.encode(e));
        }

        return o;
    }
}
