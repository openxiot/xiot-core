package cn.geekcity.xiot.spec.codec.vertx.authorization;

import cn.geekcity.xiot.spec.authorization.TemporaryAuthorizationCode;
import io.vertx.core.json.JsonObject;

public class TemporaryAuthorizationCodeCodec {

    public static TemporaryAuthorizationCode decode(JsonObject o) {
        return new TemporaryAuthorizationCode(
                o.getString("code"),
                o.getInteger("accountId", 0),
                o.getString("homeId"),
                o.getLong("createAt", 0L),
                o.getInteger("expireIn", 0)
        );
    }

    public static JsonObject encode(TemporaryAuthorizationCode x) {
        return new JsonObject()
                .put("code", x.code())
                .put("accountId", x.accountId())
                .put("homeId", x.homeId())
                .put("createAt", x.createAtTime())
                .put("expireIn", x.expireIn())
                ;
    }
}
