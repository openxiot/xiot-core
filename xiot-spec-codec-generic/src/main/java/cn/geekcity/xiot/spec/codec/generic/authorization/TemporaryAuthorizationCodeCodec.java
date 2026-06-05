package cn.geekcity.xiot.spec.codec.generic.authorization;

import cn.geekcity.xiot.spec.authorization.TemporaryAuthorizationCode;
import org.json.JSONObject;

public class TemporaryAuthorizationCodeCodec {

    public static TemporaryAuthorizationCode decode(JSONObject o) {
        return new TemporaryAuthorizationCode(
                o.getString("code"),
                o.getInt("accountId"),
                o.getString("homeId"),
                o.getLong("createAt"),
                o.getInt("expireIn")
        );
    }

    public static JSONObject encode(TemporaryAuthorizationCode x) {
        return new JSONObject()
                .put("code", x.code())
                .put("accountId", x.accountId())
                .put("homeId", x.homeId())
                .put("createAt", x.createAtTime())
                .put("expireIn", x.expireIn())
                ;
    }
}
