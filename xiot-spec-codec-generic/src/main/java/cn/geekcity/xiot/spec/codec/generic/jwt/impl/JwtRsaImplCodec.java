package cn.geekcity.xiot.spec.codec.generic.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtRsaImpl;
import org.json.JSONObject;

public class JwtRsaImplCodec {

    public static JwtRsaImpl decode(JSONObject o) {
        String publicKey = o.optString("public-key", null);
        String privateKey = o.optString("private-key", null);
        String algorithm = o.optString("algorithm", null);
        int expiresInSeconds = o.optInt("expiresInSeconds", 0);
        return new JwtRsaImpl(publicKey, privateKey, algorithm, expiresInSeconds);
    }

    public static JSONObject encode(JwtRsaImpl e) {
        JSONObject o = new JSONObject()
                .put("public-key", e.publicKey())
                .put("private-key", e.privateKey());

        if (e.expiresInSeconds() > 0) {
            o.put("expiresInSeconds", e.expiresInSeconds());
        }

        if (! e.algorithm().equals(Jwt.DEFAULT_RSA_SIGNATURE_ALGORITHM)) {
            o.put("algorithm", e.algorithm());
        }

        return o;
    }
}
