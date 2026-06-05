package cn.geekcity.xiot.utils.jwt;

import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.utils.jwt.impl.JwtServiceImpl;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.json.JsonObject;

public interface JwtService {

    static JwtService create(Vertx vertx, Logger logger, Jwt jwt) {
        return new JwtServiceImpl(vertx, logger, jwt);
    }

    String sign(JsonObject object);

    Future<JsonObject> verify(String token);
}
