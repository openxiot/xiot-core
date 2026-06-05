package cn.geekcity.xiot.spec.codec.vertx.app.authorization;

import cn.geekcity.xiot.spec.app.authorization.Authorization;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationEventbusImpl;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationHttpImpl;
import cn.geekcity.xiot.spec.app.authorization.impl.AuthorizationJwtImpl;
import cn.geekcity.xiot.spec.codec.vertx.app.authorization.impl.AuthorizationEventbusImplCodec;
import cn.geekcity.xiot.spec.codec.vertx.app.authorization.impl.AuthorizationHttpImplCodec;
import cn.geekcity.xiot.spec.codec.vertx.app.authorization.impl.AuthorizationJwtImplCodec;
import io.vertx.core.json.JsonObject;


public class AuthorizationCodec {

    public static Authorization decode(JsonObject o) {
        String type = o.getString("type", "null");

        switch (type) {
            case "eventbus":
                return AuthorizationEventbusImplCodec.decode(o.getJsonObject("eventbus", new JsonObject()));

            case "http":
                return AuthorizationHttpImplCodec.decode(o.getJsonObject("http", new JsonObject()));

            case "jwt":
                return AuthorizationJwtImplCodec.decode(o.getJsonObject("jwt", new JsonObject()));

            default:
                throw new IllegalArgumentException("Authorization Invalid: " + o.encode());
        }
    }

    public static JsonObject encode(Authorization a) {
        JsonObject o = new JsonObject();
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
