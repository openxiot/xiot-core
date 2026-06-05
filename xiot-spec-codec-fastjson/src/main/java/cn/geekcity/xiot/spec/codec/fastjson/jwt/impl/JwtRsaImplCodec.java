package cn.geekcity.xiot.spec.codec.fastjson.jwt.impl;

import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtRsaImpl;
import com.alibaba.fastjson.JSONObject;

public class JwtRsaImplCodec {

    public static JwtRsaImpl decode(JSONObject o) {
        String publicKey = o.getString("public-key");
        String privateKey = o.getString("private-key");
        String algorithm = o.getString("algorithm");
        int expiresInSeconds = o.getInteger("expiresInSeconds");
        return new JwtRsaImpl(publicKey, privateKey, algorithm, expiresInSeconds);
    }

    public static JSONObject encode(JwtRsaImpl e) {
        JSONObject o = new JSONObject()
                .fluentPut("public-key", e.publicKey())
                .fluentPut("private-key", e.privateKey());

        if (e.expiresInSeconds() > 0) {
            o.put("expiresInSeconds", e.expiresInSeconds());
        }

        if (! e.algorithm().equals(Jwt.DEFAULT_RSA_SIGNATURE_ALGORITHM)) {
            o.put("algorithm", e.algorithm());
        }

        return o;
    }
}
