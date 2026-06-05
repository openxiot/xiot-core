package cn.geekcity.xiot.spec.codec.generic.jwt;

import cn.geekcity.xiot.spec.codec.generic.jwt.impl.JwtEsImplCodec;
import cn.geekcity.xiot.spec.codec.generic.jwt.impl.JwtRsaImplCodec;
import cn.geekcity.xiot.spec.codec.generic.jwt.impl.JwtSecretsImplCodec;
import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtEsImpl;
import cn.geekcity.xiot.spec.jwt.impl.JwtRsaImpl;
import cn.geekcity.xiot.spec.jwt.impl.JwtSecretsImpl;
import org.json.JSONObject;

public class JwtCodec {

    public static Jwt decode(JSONObject o) {
        String type = o.optString("type", "null");

        switch (type) {
            case "secrets":
                return JwtSecretsImplCodec.decode(o.optJSONObject("secrets"));

            case "rsa":
                return JwtRsaImplCodec.decode(o.optJSONObject("rsa"));

            case "es":
                return JwtEsImplCodec.decode(o.optJSONObject("es"));

            default:
                throw new IllegalArgumentException("Jwt Invalid: " + o);
        }
    }

    public static JSONObject encode(Jwt a) {
        JSONObject o = new JSONObject();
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
