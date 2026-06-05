package cn.geekcity.xiot.spec.codec.vertx.jwt;

import cn.geekcity.xiot.spec.codec.vertx.jwt.impl.JwtEsImplCodec;
import cn.geekcity.xiot.spec.codec.vertx.jwt.impl.JwtRsaImplCodec;
import cn.geekcity.xiot.spec.codec.vertx.jwt.impl.JwtSecretsImplCodec;
import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtEsImpl;
import cn.geekcity.xiot.spec.jwt.impl.JwtRsaImpl;
import cn.geekcity.xiot.spec.jwt.impl.JwtSecretsImpl;
import io.vertx.core.json.JsonObject;

public class JwtCodec {

    public static Jwt decode(JsonObject o) {
        String type = o.getString("type", "null");

        switch (type) {
            case "secrets":
                return JwtSecretsImplCodec.decode(o.getJsonObject("secrets", new JsonObject()));

            case "rsa":
                return JwtRsaImplCodec.decode(o.getJsonObject("rsa", new JsonObject()));

            case "es":
                return JwtEsImplCodec.decode(o.getJsonObject("es", new JsonObject()));

            default:
                throw new IllegalArgumentException("Jwt Invalid: " + o.encode());
        }
    }

    public static JsonObject encode(Jwt a) {
        JsonObject o = new JsonObject();
        o.put("type", a.type().toString());

        if (a instanceof JwtSecretsImpl) {
            JwtSecretsImpl e = (JwtSecretsImpl) a;
            o.put("secrets", JwtSecretsImplCodec.encode(e));
        } else if (a instanceof JwtRsaImpl) {
            JwtRsaImpl e = (JwtRsaImpl) a;
            o.put("rsa", JwtRsaImplCodec.encode(e));
        } else if (a instanceof JwtEsImpl) {
            JwtEsImpl e = (JwtEsImpl) a;
            o.put("es", JwtEsImplCodec.encode(e));
        }

        return o;
    }
}
