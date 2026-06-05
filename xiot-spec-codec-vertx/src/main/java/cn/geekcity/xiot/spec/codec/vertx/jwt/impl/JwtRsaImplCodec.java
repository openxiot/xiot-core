package cn.geekcity.xiot.spec.codec.vertx.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtRsaImpl;
import io.vertx.core.json.JsonObject;

public class JwtRsaImplCodec {

    public static JwtRsaImpl decode(JsonObject o) {
        String publicKey = o.getString("public-key", null);
        String privateKey = o.getString("private-key", null);
        String algorithm = o.getString("algorithm", null);
        int expiresInSeconds = o.getInteger("expiresInSeconds", 0);
        return new JwtRsaImpl(publicKey, privateKey, algorithm, expiresInSeconds);
    }

    public static JsonObject encode(JwtRsaImpl e) {
        JsonObject o = new JsonObject()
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
