package cn.geekcity.xiot.spec.codec.fastjson.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtEsImpl;
import com.alibaba.fastjson.JSONObject;

public class JwtEsImplCodec {

    public static JwtEsImpl decode(JSONObject o) {
        String publicKey = o.getString("public-key");
        String privateKey = o.getString("private-key");
        String algorithm = o.getString("algorithm");
        int expiresInSeconds = o.getInteger("expiresInSeconds");
        return new JwtEsImpl(publicKey, privateKey, algorithm, expiresInSeconds);
    }

    public static JSONObject encode(JwtEsImpl e) {
        JSONObject o = new JSONObject()
                .fluentPut("public-key", e.publicKey())
                .fluentPut("private-key", e.privateKey());

        if (e.expiresInSeconds() > 0) {
            o.put("expiresInSeconds", e.expiresInSeconds());
        }

        if (! e.algorithm().equals(Jwt.DEFAULT_ES_SIGNATURE_ALGORITHM)) {
            o.put("algorithm", e.algorithm());
        }

        return o;
    }
}
