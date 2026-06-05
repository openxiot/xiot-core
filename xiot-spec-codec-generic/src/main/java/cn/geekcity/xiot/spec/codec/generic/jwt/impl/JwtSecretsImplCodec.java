package cn.geekcity.xiot.spec.codec.generic.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtSecretsImpl;
import org.json.JSONObject;

public class JwtSecretsImplCodec {

    public static JwtSecretsImpl decode(JSONObject o) {
        String key = o.optString("key", null);
        String algorithm = o.optString("algorithm", null);
        int expiresInSeconds = o.optInt("expiresInSeconds", 0);
        return new JwtSecretsImpl(key, algorithm, expiresInSeconds);
    }

    public static JSONObject encode(JwtSecretsImpl e) {
        JSONObject o = new JSONObject()
                .put("key", e.key());

        if (e.expiresInSeconds() > 0) {
            o.put("expiresInSeconds", e.expiresInSeconds());
        }

        if (! e.algorithm().equals(Jwt.DEFAULT_SECRETS_SIGNATURE_ALGORITHM)) {
            o.put("algorithm", e.algorithm());
        }

        return o;
    }
}
