package cn.geekcity.xiot.spec.codec.vertx.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtSecretsImpl;
import io.vertx.core.json.JsonObject;

public class JwtSecretsImplCodec {

    public static JwtSecretsImpl decode(JsonObject o) {
        String key = o.getString("key", null);
        String algorithm = o.getString("algorithm", null);
        int expiresInSeconds = o.getInteger("expiresInSeconds", 0);
        return new JwtSecretsImpl(key, algorithm, expiresInSeconds);
    }

    public static JsonObject encode(JwtSecretsImpl e) {
        JsonObject o = new JsonObject()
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
