package cn.geekcity.xiot.spec.codec.fastjson.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtSecretsImpl;
import com.alibaba.fastjson.JSONObject;

public class JwtSecretsImplCodec {

    public static JwtSecretsImpl decode(JSONObject o) {
        String key = o.getString("key");
        String algorithm = o.getString("algorithm");
        Integer expiresInSeconds = o.getInteger("expiresInSeconds");
        return new JwtSecretsImpl(key, algorithm, expiresInSeconds);
    }

    public static JSONObject encode(JwtSecretsImpl e) {
        JSONObject o = new JSONObject()
                .fluentPut("key", e.key());

        if (e.expiresInSeconds() > 0) {
            o.put("expiresInSeconds", e.expiresInSeconds());
        }

        if (! e.algorithm().equals(Jwt.DEFAULT_SECRETS_SIGNATURE_ALGORITHM)) {
            o.put("algorithm", e.algorithm());
        }

        return o;
    }
}
