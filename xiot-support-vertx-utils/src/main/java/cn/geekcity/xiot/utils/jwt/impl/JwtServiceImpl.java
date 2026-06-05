package cn.geekcity.xiot.utils.jwt.impl;

import cn.geekcity.xiot.spec.error.HttpError;
import cn.geekcity.xiot.spec.jwt.Jwt;
import cn.geekcity.xiot.spec.jwt.impl.JwtEsImpl;
import cn.geekcity.xiot.spec.jwt.impl.JwtRsaImpl;
import cn.geekcity.xiot.spec.jwt.impl.JwtSecretsImpl;
import cn.geekcity.xiot.utils.jwt.JwtService;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.auth.JWTOptions;
import io.vertx.ext.auth.PubSecKeyOptions;
import io.vertx.ext.auth.User;
import io.vertx.ext.auth.jwt.JWTAuth;
import io.vertx.ext.auth.jwt.JWTAuthOptions;

public class JwtServiceImpl implements JwtService {
    private static final String TAG = JwtServiceImpl.class.getName();
    private final Logger logger;
    private final Jwt jwt;
    private final JWTAuth provider;

    public JwtServiceImpl(Vertx vertx, Logger logger, Jwt jwt) {
        this.logger = logger;
        this.jwt = jwt;
        this.provider = create(vertx, jwt);
    }

    @Override
    public String sign(JsonObject object) {
        JWTOptions options = new JWTOptions().setExpiresInSeconds(jwt.expiresInSeconds());

        if (! jwt.algorithm().equals(Jwt.DEFAULT_SECRETS_SIGNATURE_ALGORITHM)) {
            options.setAlgorithm(jwt.algorithm());
        }

        return this.provider.generateToken(object, options);
    }

    @Override
    public Future<JsonObject> verify(String token) {
        Promise<JsonObject> promise = Promise.promise();

        if (token != null) {
            this.provider.authenticate(new JsonObject().put("token", token), x -> {
                if (x.failed()) {
                    logger.info(String.format("invalid token: %s => %s", token, x.cause().getMessage()));
                    promise.fail(new HttpError(401, "invalid token", x.cause().getMessage()));
                    return;
                }

                User user = x.result();
                promise.complete(user.principal());
            });
        } else {
            promise.fail("token is null");
        }

        return promise.future();
    }

    private JWTAuth create(Vertx vertx, Jwt config) {
        switch (config.type()) {
            case SECRETS:
                return createBySecrets(vertx, (JwtSecretsImpl) config);

            case RSA:
                return createByRSA(vertx, (JwtRsaImpl) config);

            case ES:
                return createByES(vertx, (JwtEsImpl) config);

            default:
                logger.error( "unsupported type: " + config.type());
                return null;
        }
    }

    /**
     * 1. 使用 secrets（对称秘钥）
     *  JWT的默认签名方法称为 HS256。 HS 默认表示为 HMAC 加密 使用 SHA256。
     * @param vertx vertx
     * @param secrets 对称秘钥的配置
     * @return JWTAuth
     */
    private JWTAuth createBySecrets(Vertx vertx, JwtSecretsImpl secrets) {
        return JWTAuth.create(
                vertx,
                new JWTAuthOptions()
                        .addPubSecKey(
                                new PubSecKeyOptions()
                                        .setAlgorithm(secrets.algorithm())
                                        .setBuffer(secrets.key())
                        )
        );
    }

    /**
     * 2.1 使用RSA算法（非对称秘钥）
     * @param vertx vertx
     * @param rsa RAS公私钥配置
     * @return JWTAuth
     */
    private JWTAuth createByRSA(Vertx vertx, JwtRsaImpl rsa) {
        return JWTAuth.create(
                vertx,
                new JWTAuthOptions()
                        .addPubSecKey(
                                new PubSecKeyOptions()
                                        .setAlgorithm(rsa.algorithm())
                                        .setBuffer(rsa.publicKey()))
                        .addPubSecKey(
                                new PubSecKeyOptions()
                                        .setAlgorithm(rsa.algorithm())
                                        .setBuffer(rsa.privateKey())
                        )
        );
    }

    /**
     * 2.2 使用椭圆曲线算法（非对称秘钥）
     * @param vertx vertx
     * @param es 椭圆曲线加密算法配置
     * @return JWTAuth
     */
    private JWTAuth createByES(Vertx vertx, JwtEsImpl es) {
        return JWTAuth.create(
                vertx,
                new JWTAuthOptions()
                        .addPubSecKey(
                                new PubSecKeyOptions()
                                        .setAlgorithm(es.algorithm())
                                        .setBuffer(es.publicKey()))
                        .addPubSecKey(
                                new PubSecKeyOptions()
                                        .setAlgorithm(es.algorithm())
                                        .setBuffer(es.privateKey())
                        )
        );
    }

//    /**
//     * 3. 使用 Java Keystore 文件（对称加密公钥）
//     * @param vertx vertx
//     * @return JWTAuth
//     */
//    private JWTAuth createByKeystore(Vertx vertx) {
//        return JWTAuth.create(vertx, new JWTAuthOptions()
//                .addPubSecKey(new PubSecKeyOptions()
//                        .setAlgorithm("HS256")
//                        .setBuffer("keyboard cat")));
//    }
}
